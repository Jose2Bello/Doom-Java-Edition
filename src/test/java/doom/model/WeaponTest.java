package doom.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeaponTest {

    private Weapon weapon() {
        return new Weapon(25f, 0.2f, 40f, 3, 1f);
    }

    @Test
    void startsWithFullMagazine() {
        Weapon weapon = weapon();

        assertEquals(3, weapon.ammo());
        assertEquals(3, weapon.capacity());
        assertTrue(weapon.canFire());
    }

    @Test
    void firingConsumesOneRound() {
        Weapon weapon = weapon();

        weapon.fire();

        assertEquals(2, weapon.ammo());
        assertFalse(weapon.canFire());
    }

    @Test
    void cooldownBlocksNextShot() {
        Weapon weapon = weapon();

        weapon.fire();
        weapon.update(0.1f);
        assertFalse(weapon.canFire());

        weapon.update(0.2f);
        assertTrue(weapon.canFire());
    }

    @Test
    void cannotFireWithoutRounds() {
        Weapon weapon = weapon();

        weapon.fire();
        weapon.update(1f);
        weapon.fire();
        weapon.update(1f);
        weapon.fire();

        assertEquals(0, weapon.ammo());
        assertFalse(weapon.canFire());
    }

    @Test
    void reloadFillsMagazineAfterTime() {
        Weapon weapon = weapon();
        weapon.fire();

        assertTrue(weapon.startReload());
        assertTrue(weapon.reloading());
        assertFalse(weapon.canFire());

        weapon.update(0.5f);
        assertTrue(weapon.reloading());

        weapon.update(0.6f);
        assertFalse(weapon.reloading());
        assertEquals(3, weapon.ammo());
        assertEquals(14, weapon.reserve());
    }

    @Test
    void reloadConsumesReserve() {
        Weapon weapon = new Weapon(25f, 0.2f, 40f, 3, 1f, 5);
        weapon.fire();
        weapon.fire();
        weapon.update(1f);
        weapon.update(1f);

        assertTrue(weapon.startReload());
        weapon.update(1.1f);

        assertEquals(3, weapon.ammo());
        assertEquals(3, weapon.reserve());
    }

    @Test
    void cannotReloadWithoutReserve() {
        Weapon weapon = new Weapon(25f, 0.2f, 40f, 2, 1f, 0);
        weapon.fire();

        assertFalse(weapon.startReload());
    }

    @Test
    void ammoBoxIncreasesReserve() {
        Weapon weapon = new Weapon(25f, 0.2f, 40f, 3, 1f, 5);
        weapon.fire();
        weapon.update(1f);

        assertTrue(weapon.addReserve(4));
        assertEquals(9, weapon.reserve());
    }

    @Test
    void doesNotReloadWithFullMagazine() {
        Weapon weapon = weapon();

        assertFalse(weapon.startReload());
        assertFalse(weapon.reloading());
    }

    @Test
    void firingStartsFireAnimation() {
        Weapon weapon = weapon();

        weapon.fire();
        assertTrue(weapon.firing());

        weapon.update(0.5f);
        assertFalse(weapon.firing());
    }

    @Test
    void resetLeavesWeaponReady() {
        Weapon weapon = weapon();
        weapon.fire();
        weapon.startReload();

        weapon.reset();

        assertEquals(3, weapon.ammo());
        assertFalse(weapon.reloading());
        assertTrue(weapon.canFire());
    }

    @Test
    void resetRestoresInitialReserve() {
        Weapon weapon = new Weapon(25f, 0.2f, 40f, 3, 1f, 7);

        weapon.fire();
        weapon.update(1f);
        weapon.addReserve(5);
        assertEquals(12, weapon.reserve());

        weapon.reset();

        assertEquals(3, weapon.ammo());
        assertEquals(7, weapon.reserve());
    }

    @Test
    void defaultShotgunHasEightRoundsAndAFullReserve() {
        Weapon weapon = new Weapon();

        assertEquals(8, weapon.ammo());
        assertEquals(8, weapon.capacity());
        assertEquals(40, weapon.reserve());
        assertEquals(64, weapon.maxReserve());
    }

    @Test
    void ammoPickupFillsMagazineBeforeReserve() {
        Weapon weapon = new Weapon(25f, 0.2f, 40f, 4, 1f, 4);
        weapon.fire();
        weapon.update(1f);
        weapon.fire();
        weapon.update(1f);

        assertEquals(2, weapon.ammo());
        assertTrue(weapon.addAmmo(5));

        assertEquals(4, weapon.ammo());
        assertEquals(7, weapon.reserve());
    }

    @Test
    void reserveNeverExceedsItsCap() {
        Weapon weapon = new Weapon(25f, 0.2f, 40f, 3, 1f, 0);

        assertTrue(weapon.addAmmo(100));
        assertEquals(3, weapon.ammo());
        assertEquals(24, weapon.reserve());
        assertFalse(weapon.addAmmo(10));
    }

    @Test
    void meleeOnlyWorksWhenAmmoAndReserveAreEmpty() {
        Weapon weapon = new Weapon(25f, 0.2f, 40f, 1, 1f, 0);

        assertFalse(weapon.canMelee());
        weapon.fire();

        assertTrue(weapon.melee());
        assertTrue(weapon.firing());
        assertFalse(weapon.canMelee());

        weapon.update(Weapon.MELEE_COOLDOWN);
        assertTrue(weapon.canMelee());
    }

    @Test
    void meleeNeedsTheWeaponToBeReady() {
        Weapon weapon = new Weapon(25f, 0.2f, 40f, 1, 1f, 1);
        weapon.fire();
        assertTrue(weapon.startReload());

        assertFalse(weapon.melee());
    }
}
