package doom.systems;

import doom.app.GameSession;
import doom.app.GameState;
import doom.audio.Audio;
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
 * Disparo del jugador.
 *
 * <p>El rayo sale de la cámara y se detiene en la pared más cercana. Los
 * enemigos se prueban contra una esfera generosa alrededor de su centro para
 * que apuntar sea cómodo sin depender de sus colliders.</p>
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
    private Audio audio;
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
        audio = services.find(Audio.class).orElse(null);
    }

    @Override
    public void onFrame(FrameContext frame) {
        if (session.runId() != lastRunId) {
            weapon.reset();
            lastRunId = session.runId();
        }
        weapon.update((float) frame.frameDeltaSeconds());

        if (session.state() != GameState.PLAYING || !player.alive()) {
            return;
        }

        if (input.wasPressed("reload") && weapon.startReload()) {
            play(Audio.Sound.RELOAD);
        }

        if (!weapon.canFire() || !input.wasPressed("shoot")) {
            return;
        }
        weapon.fire();
        play(Audio.Sound.BLAST);
        fire();

        if (weapon.ammo() == 0 && weapon.startReload()) {
            play(Audio.Sound.RELOAD);
        }
    }

    private void play(Audio.Sound sound) {
        if (audio != null) {
            audio.play(sound);
        }
    }

    private void fire() {
        Vec3 origin = camera.position();
        Vec3 direction = camera.forward().normalize();
        Optional<RayHit> wall = collision.raycast(origin, direction, weapon.range(),
                CollisionLayers.WORLD);
        float wallDistance = wall.map(RayHit::distance).orElse(weapon.range());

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

        if (targetEnemy.receiveDamage(weapon.damage())) {
            session.addKill();
            session.addScore(targetEnemy.scoreValue());
            session.hitMarker(0.3f);
            world.destroy(target);
            play(Audio.Sound.DEATH);
            lootDropper.drop(world, position, player);
        } else {
            play(Audio.Sound.HIT);
        }
    }
}
