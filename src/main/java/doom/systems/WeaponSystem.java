package doom.systems;

import doom.app.GameSession;
import doom.app.GameState;
import doom.audio.Sound;
import doom.audio.SoundPlayer;
import doom.model.CollisionLayers;
import doom.model.Enemy;
import doom.model.LootDropper;
import doom.model.Player;
import doom.model.Weapon;
import mandarina.collision.CollisionWorld;
import mandarina.collision.RayHit;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;
import mandarina.ecs.Entity;
import mandarina.ecs.World;
import mandarina.input.Input;
import mandarina.math.Transform;
import mandarina.math.Vec3;
import mandarina.render.Camera;
import mandarina.render.TextureData;

import java.util.Optional;

/**
 * Disparo del jugador y culatazo de emergencia.
 *
 * <p>El rayo sale de la cámara y se detiene en la pared más cercana. Los
 * enemigos se prueban contra una esfera generosa alrededor de su centro para
 * que apuntar sea cómodo sin depender de sus colliders. Cuando no queda
 * ninguna bala, el clic ejecuta un culatazo corto para que el jugador nunca
 * quede totalmente indefenso.</p>
 */
@EngineModule(id = "weapon", priority = 910, autoInstall = false)
public final class WeaponSystem implements FreeStep {

    private final LootDropper lootDropper;

    private Camera camera;
    private Input input;
    private World world;
    private CollisionWorld collision;
    private GameSession session;
    private Player player;
    private Weapon weapon;
    private SoundPlayer sounds;
    private int lastRunId = -1;

    /**
     * @param healthTexture sprite del botiquín
     * @param ammoTexture   sprite de la caja de munición
     */
    public WeaponSystem(TextureData healthTexture, TextureData ammoTexture) {
        this.lootDropper = new LootDropper(healthTexture, ammoTexture);
    }

    @Override
    public void onStart(EngineServices services) {
        camera = services.require(Camera.class, "weapon");
        input = services.require(Input.class, "weapon");
        world = services.require(World.class, "weapon");
        collision = services.require(CollisionWorld.class, "weapon");
        session = services.require(GameSession.class, "weapon");
        player = services.require(Player.class, "weapon");
        weapon = services.require(Weapon.class, "weapon");
        sounds = services.require(SoundPlayer.class, "weapon");
    }

    @Override
    public void onFrame(FrameContext frame) {
        if (session.runId() != lastRunId) {
            weapon.reset();
            lootDropper.reset();
            lastRunId = session.runId();
        }
        weapon.update((float) frame.frameDeltaSeconds());

        if (session.state() != GameState.PLAYING || !player.alive()) {
            return;
        }

        if (input.wasPressed("reload") && weapon.startReload()) {
            sounds.play(Sound.RELOAD);
        }

        if (!input.wasPressed("shoot")) {
            return;
        }

        if (weapon.canFire()) {
            weapon.fire();
            sounds.play(Sound.BLAST);
            fire(weapon.damage(), weapon.range());
            if (weapon.ammo() == 0 && weapon.startReload()) {
                sounds.play(Sound.RELOAD);
            }
            return;
        }

        if (weapon.ammo() == 0 && weapon.reserve() > 0 && !weapon.reloading()
                && weapon.startReload()) {
            sounds.play(Sound.RELOAD);
            return;
        }

        if (weapon.melee()) {
            sounds.play(Sound.MELEE);
            fire(Weapon.MELEE_DAMAGE, Weapon.MELEE_RANGE);
        }
    }

    private void fire(float damage, float range) {
        Vec3 origin = camera.position();
        Vec3 direction = camera.forward().normalize();
        Optional<RayHit> wall = collision.raycast(origin, direction, range,
                CollisionLayers.WORLD);
        float wallDistance = wall.map(RayHit::distance).orElse(range);

        Entity target = null;
        Enemy targetEnemy = null;
        float bestDistance = wallDistance;

        for (Entity entity : world.query(Transform.class, Enemy.class)) {
            Enemy enemy = world.require(entity, Enemy.class);
            if (enemy.dead()) {
                continue;
            }
            Vec3 center = world.require(entity, Transform.class).position;
            Vec3 toCenter = center.sub(origin);
            float distance = toCenter.dot(direction);
            if (distance < 0 || distance >= bestDistance) {
                continue;
            }
            Vec3 closest = origin.add(direction.scale(distance));
            float radius = enemy.hitRadius();
            if (closest.sub(center).lengthSquared() <= radius * radius) {
                target = entity;
                targetEnemy = enemy;
                bestDistance = distance;
            }
        }

        if (target == null || targetEnemy == null) {
            return;
        }

        session.hitMarker(0.15f);
        Vec3 position = world.require(target, Transform.class).position;

        if (targetEnemy.receiveDamage(damage)) {
            session.addKill();
            session.addScore(targetEnemy.scoreValue());
            session.hitMarker(0.3f);
            world.destroy(target);
            sounds.play(Sound.DEATH);
            lootDropper.drop(world, dropPoint(position), player, weapon);
        } else {
            sounds.play(Sound.HIT);
        }
    }

    private Vec3 dropPoint(Vec3 enemyCenter) {
        Vec3 origin = enemyCenter.add(new Vec3(0f, 0.2f, 0f));
        Optional<RayHit> floor = collision.raycast(origin, new Vec3(0f, -1f, 0f),
                20f, CollisionLayers.WORLD);
        return floor.map(RayHit::point).orElseGet(() -> Enemy.groundOf(enemyCenter));
    }
}
