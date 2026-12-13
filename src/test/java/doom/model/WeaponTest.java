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
}
