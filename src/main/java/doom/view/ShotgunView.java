package doom.view;

import doom.app.GameSession;
import doom.app.GameState;
import doom.model.Weapon;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;
import mandarina.math.Vec4;
import mandarina.render.Anchor;
import mandarina.render.TextureData;
import mandarina.render.Ui;
import mandarina.render.UiLayer;

import java.util.ArrayList;
import java.util.List;

/**
 * Dibuja la escopeta en primera persona.
 *
 * <p>La hoja de sprites tiene diez fotogramas de 128x144 en una fila. El
 * fotograma se elige segun el estado del arma: reposo, disparo o recarga.</p>
 */
@EngineModule(id = "shotgun-view", priority = 988, autoInstall = false)
public final class ShotgunView implements FreeStep {

    private static final int ANCHO_FOTOGRAMA = 128;
    private static final int ALTO_FOTOGRAMA = 144;
    private static final float ESCALA = 4f;

    private static final int[] SECUENCIA_DISPARO = {1, 2, 3, 4, 5, 6, 0};
    private static final int[] SECUENCIA_RECARGA = {7, 8, 9, 4, 5, 6, 0};

    private final List<TextureData> fotogramas;
    private final Vec4 tinte = new Vec4(1f, 1f, 1f, 1f);

    private Ui ui;
    private Weapon weapon;
    private GameSession session;

    /**
     * @param hoja hoja de sprites de la escopeta
     */
    public ShotgunView(TextureData hoja) {
        this.fotogramas = dividir(hoja);
    }

    @Override
    public void onStart(EngineServices services) {
        ui = services.require(Ui.class, "shotgun-view");
        weapon = services.require(Weapon.class, "shotgun-view");
        session = services.require(GameSession.class, "shotgun-view");
    }

    @Override
    public void onFrame(FrameContext frame) {
        if (session.state() != GameState.PLAYING) {
            return;
        }

        TextureData actual;
        if (weapon.reloading()) {
            actual = fotogramas.get(indice(SECUENCIA_RECARGA, weapon.reloadProgress()));
        } else if (weapon.firing()) {
            actual = fotogramas.get(indice(SECUENCIA_DISPARO, weapon.fireAnimProgress()));
        } else {
            actual = fotogramas.get(0);
        }

        ui.layer(UiLayer.HUD);
        ui.image(actual, Anchor.BOTTOM_CENTER, 0f, 0f,
                ANCHO_FOTOGRAMA * ESCALA, ALTO_FOTOGRAMA * ESCALA, tinte);
        ui.layer(UiLayer.DEFAULT);
    }

    private static int indice(int[] secuencia, float progreso) {
        int posicion = (int) (Math.max(0f, Math.min(0.999f, progreso)) * secuencia.length);
        return secuencia[Math.min(secuencia.length - 1, posicion)];
    }

    private static List<TextureData> dividir(TextureData hoja) {
        int columnas = Math.max(1, hoja.width() / ANCHO_FOTOGRAMA);
        List<TextureData> lista = new ArrayList<>(columnas);
        byte[] origen = hoja.rgba();

        for (int columna = 0; columna < columnas; columna++) {
            byte[] destino = new byte[ANCHO_FOTOGRAMA * ALTO_FOTOGRAMA * 4];
            for (int y = 0; y < ALTO_FOTOGRAMA; y++) {
                int desde = (y * hoja.width() + columna * ANCHO_FOTOGRAMA) * 4;
                System.arraycopy(origen, desde, destino, y * ANCHO_FOTOGRAMA * 4,
                        ANCHO_FOTOGRAMA * 4);
            }
            lista.add(new TextureData(ANCHO_FOTOGRAMA, ALTO_FOTOGRAMA, destino));
        }

        return lista;
    }
}
