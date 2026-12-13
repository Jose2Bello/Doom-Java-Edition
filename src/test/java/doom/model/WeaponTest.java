package doom.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeaponTest {

    private Weapon arma() {
        return new Weapon(25f, 0.2f, 40f, 3, 1f);
    }

    @Test
    void empiezaConElCargadorLleno() {
        Weapon arma = arma();

        assertEquals(3, arma.ammo());
        assertEquals(3, arma.capacity());
        assertTrue(arma.canFire());
    }

    @Test
    void dispararConsumeUnaBala() {
        Weapon arma = arma();

        arma.fire();

        assertEquals(2, arma.ammo());
        assertFalse(arma.canFire());
    }

    @Test
    void elEnfriamientoBloqueaElSiguienteDisparo() {
        Weapon arma = arma();

        arma.fire();
        arma.update(0.1f);
        assertFalse(arma.canFire());

        arma.update(0.2f);
        assertTrue(arma.canFire());
    }

    @Test
    void sinBalasNoSePuedeDisparar() {
        Weapon arma = arma();

        arma.fire();
        arma.update(1f);
        arma.fire();
        arma.update(1f);
        arma.fire();

        assertEquals(0, arma.ammo());
        assertFalse(arma.canFire());
    }

    @Test
    void laRecargaLlenaElCargadorTrasElTiempo() {
        Weapon arma = arma();
        arma.fire();

        assertTrue(arma.startReload());
        assertTrue(arma.reloading());
        assertFalse(arma.canFire());

        arma.update(0.5f);
        assertTrue(arma.reloading());

        arma.update(0.6f);
        assertFalse(arma.reloading());
        assertEquals(3, arma.ammo());
    }

    @Test
    void noSeRecargaConElCargadorLleno() {
        Weapon arma = arma();

        assertFalse(arma.startReload());
        assertFalse(arma.reloading());
    }

    @Test
    void reiniciarDejaElArmaLista() {
        Weapon arma = arma();
        arma.fire();
        arma.startReload();

        arma.reset();

        assertEquals(3, arma.ammo());
        assertFalse(arma.reloading());
        assertTrue(arma.canFire());
    }
}
