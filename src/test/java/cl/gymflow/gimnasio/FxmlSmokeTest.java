package cl.gymflow.gimnasio;

import cl.gymflow.gimnasio.controller.Cargable;
import cl.gymflow.gimnasio.controller.RepositoryAware;
import cl.gymflow.gimnasio.repository.GimnasioRepository;
import cl.gymflow.gimnasio.repository.RepositoryFactory;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifica que todos los archivos FXML se carguen y que los controladores
 * se enlacen correctamente. Requiere entorno gráfico y base de datos activa.
 * Ejecutar con: mvn "-Djavafx.test=true" test
 */
@EnabledIfSystemProperty(named = "javafx.test", matches = "true")
class FxmlSmokeTest {

    private static final List<String> VISTAS = List.of(
            "/fxml/dashboard-view.fxml",
            "/fxml/socios-view.fxml",
            "/fxml/membresias-view.fxml",
            "/fxml/pagos-view.fxml",
            "/fxml/entrenadores-view.fxml",
            "/fxml/reportes-view.fxml",
            "/fxml/socio-form.fxml",
            "/fxml/membresia-form.fxml",
            "/fxml/pago-form.fxml",
            "/fxml/entrenador-form.fxml"
    );

    @BeforeAll
    static void iniciarJavaFx() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException e) {
            // El toolkit ya estaba iniciado por otra prueba.
        }
    }

    @AfterAll
    static void detenerJavaFx() {
        Platform.exit();
    }

    @Test
    void cargaTodasLasVistas() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();

        Platform.runLater(() -> {
            try {
                GimnasioRepository repository = RepositoryFactory.crear();
                for (String ruta : VISTAS) {
                    FXMLLoader loader = new FXMLLoader(FxmlSmokeTest.class.getResource(ruta));
                    Parent root = loader.load();
                    assertNotNull(root, "La vista no se pudo cargar: " + ruta);

                    Object controlador = loader.getController();
                    if (controlador instanceof RepositoryAware aware) {
                        aware.setRepository(repository);
                    }
                    if (controlador instanceof Cargable cargable) {
                        cargable.cargarDatos();
                    }
                    System.out.println("Vista cargada correctamente: " + ruta);
                    guardarPreview(root, ruta);
                }

                FXMLLoader mainLoader = new FXMLLoader(FxmlSmokeTest.class.getResource("/fxml/main-view.fxml"));
                Parent mainRoot = mainLoader.load();
                assertNotNull(mainRoot);
                System.out.println("Vista principal cargada correctamente.");

                Scene scene = new Scene(mainRoot, 1280, 800);
                scene.getStylesheets().add(
                        FxmlSmokeTest.class.getResource("/css/styles.css").toExternalForm());
                mainRoot.applyCss();
                mainRoot.layout();
                guardarCaptura(scene);
            } catch (Throwable t) {
                error.set(t);
            } finally {
                latch.countDown();
            }
        });

        assertTrue(latch.await(60, TimeUnit.SECONDS), "La carga de las vistas excedió el tiempo máximo.");
        if (error.get() != null) {
            throw new AssertionError("Error al cargar las vistas: " + error.get().getMessage(), error.get());
        }
    }

    /**
     * Guarda una captura de cada vista secundaria para revisar el resultado
     * visual de la interfaz durante las pruebas.
     */
    private void guardarPreview(Parent root, String ruta) throws IOException {
        Scene scene = new Scene(root, 1000, 700);
        scene.getStylesheets().add(
                FxmlSmokeTest.class.getResource("/css/styles.css").toExternalForm());
        root.applyCss();
        root.layout();
        String nombre = ruta.substring(ruta.lastIndexOf('/') + 1).replace(".fxml", "");
        guardarCaptura(scene, "target/preview-" + nombre + ".png");
    }

    /**
     * Guarda una captura de la vista principal para revisar el resultado visual
     * de la interfaz durante las pruebas.
     */
    private void guardarCaptura(Scene scene) throws IOException {
        guardarCaptura(scene, "target/dashboard-preview.png");
    }

    private void guardarCaptura(Scene scene, String archivo) throws IOException {
        WritableImage imagen = scene.snapshot(null);
        int ancho = (int) imagen.getWidth();
        int alto = (int) imagen.getHeight();
        BufferedImage buffered = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        PixelReader reader = imagen.getPixelReader();
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                buffered.setRGB(x, y, reader.getArgb(x, y));
            }
        }
        File destino = new File(archivo);
        ImageIO.write(buffered, "png", destino);
        System.out.println("Captura de la interfaz guardada en: " + destino.getAbsolutePath());
    }
}
