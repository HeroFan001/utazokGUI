import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Main extends Application {

    private List<utazo> osszes = new ArrayList<>();
    private ObservableList<String> varosLista  = FXCollections.observableArrayList();
    private ObservableList<String> utazoLista  = FXCollections.observableArrayList();
    private ListView<String> varosView  = new ListView<>(varosLista);
    private ListView<String> utazoView  = new ListView<>(utazoLista);

    @Override
    public void start(Stage stage) {
        // Menü
        MenuBar menuBar = new MenuBar();

        Menu fajlMenu = new Menu("Fájl");
        MenuItem megnyitas = new MenuItem("Megnyitás");
        megnyitas.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+O"));
        MenuItem kilepes = new MenuItem("Kilépés");
        fajlMenu.getItems().addAll(megnyitas, kilepes);

        Menu sugoMenu = new Menu("Súgó");
        MenuItem nevjegy = new MenuItem("Névjegy");
        sugoMenu.getItems().add(nevjegy);

        menuBar.getMenus().addAll(fajlMenu, sugoMenu);

        // Két lista egymás mellett
        varosView.setPrefSize(200, 300);
        utazoView.setPrefSize(200, 300);

        HBox listak = new HBox(10, varosView, utazoView);
        listak.setPadding(new Insets(10));
        HBox.setHgrow(varosView,  Priority.ALWAYS);
        HBox.setHgrow(utazoView, Priority.ALWAYS);

        VBox gyoker = new VBox(menuBar, listak);
        VBox.setVgrow(listak, Priority.ALWAYS);

        Scene scene = new Scene(gyoker, 500, 350);
        stage.setTitle("UtazasGUI");
        stage.setScene(scene);
        stage.show();

        // Bal lista kattintás → jobb lista frissül
        varosView.getSelectionModel().selectedItemProperty().addListener(
            (obs, regi, uj) -> frissitUtazok(uj));

        // Megnyitás
        megnyitas.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV fájlok", "*.csv"));
            File f = fc.showOpenDialog(stage);
            if (f != null) betolt(f);
        });

        kilepes.setOnAction(e -> stage.close());

        nevjegy.setOnAction(e -> {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Névjegy");
            a.setHeaderText("UtazasGUI");
            a.setContentText("Utazás nyilvántartó alkalmazás");
            a.showAndWait();
        });
    }

    private void betolt(File f) {
        osszes.clear();
        try (Scanner sc = new Scanner(f, StandardCharsets.UTF_8)) {
            // NINCS fejléc
            while (sc.hasNextLine()) {
                String sor = sc.nextLine();
                if (!sor.isBlank()) osszes.add(new utazo(sor));
            }
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            return;
        }

        // Városok ismétlés nélkül, ABC sorrendben
        Set<String> varosSet = new TreeSet<>();
        for (utazo u : osszes) varosSet.add(u.varos);

        varosLista.clear();
        varosLista.addAll(varosSet);
        utazoLista.clear();

        // Első város automatikusan kiválasztva
        if (!varosLista.isEmpty()) {
            varosView.getSelectionModel().selectFirst();
        }
    }

    private void frissitUtazok(String varos) {
        utazoLista.clear();
        if (varos == null) return;
        for (utazo u : osszes) {
            if (u.varos.equals(varos)) {
                utazoLista.add(String.format("%s (%02d.%02d. %02d:%02d)",
                        u.nev, u.honap, u.nap, u.ora, u.perc));
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
