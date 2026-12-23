import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.prefs.Preferences;

public class LoginApp extends Application{
    private static final String SAMPLE_USER = "root";
    private static final String SAMPLE_PASS = "140924";
    private static final String PREF_USER = "remembered_user";

    private final Preferences prefs = Preferences.userNodeForPackage(LoginApp.class);

    private final TextField txtUsername = new TextField();
    private final PasswordField txtPassword = new PasswordField();
    private final TextField txtPasswordPlain = new TextField();
    private final CheckBox chkShowPass = new CheckBox("Hiện mật khẩu");
    private final CheckBox chkRemember = new CheckBox("Ghi nhớ đăng nhập");
    private final Label lblError = new Label();
    private final Button btnLogin = new Button("Đăng nhập");

    private Stage stage;
    private VBox card;

    @Override
    public void start(Stage stage){
        this.stage = stage;


        Node logo = buildLogo();

        Label title = new Label("QUẢN LÝ SINH VIÊN");
        title.getStyleClass().add("login-title");
        Label subtitle = new Label("Đăng nhập để tiếp tục");
        subtitle.getStyleClass().add("muted");
        VBox heading = new VBox(4, logo, title, subtitle);
        heading.setAlignment(Pos.CENTER);
        VBox.setMargin(title, new Insets(10, 0, 0, 0));


        txtUsername.setPromptText("Nhập tên đăng nhập");
        txtPassword.setPromptText("Nhập mật khẩu");
        txtPasswordPlain.setPromptText("Nhập mật khẩu");
        txtPasswordPlain.textProperty().bindBidirectional(txtPassword.textProperty());
        txtPasswordPlain.setVisible(false);
        StackPane passBox = new StackPane(txtPassword, txtPasswordPlain);

        chkShowPass.selectedProperty().addListener((obs, was, show) -> {
            txtPasswordPlain.setVisible(show);
            txtPassword.setVisible(!show);
            TextField active = show ? txtPasswordPlain : txtPassword;
            active.requestFocus();
            active.positionCaret(active.getLength());
        });

        HBox options = new HBox(18, chkShowPass, chkRemember);
        options.setAlignment(Pos.CENTER_LEFT);


        lblError.getStyleClass().add("error-label");
        lblError.setWrapText(true);
        lblError.setMaxWidth(Double.MAX_VALUE);
        lblError.setVisible(false);
        lblError.setManaged(false);
        txtUsername.textProperty().addListener((obs, o, n) -> hideError());
        txtPassword.textProperty().addListener((obs, o, n) -> hideError());


        btnLogin.getStyleClass().add("btn-primary");
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setDefaultButton(true);          // Enter = Đăng nhập
        btnLogin.setOnAction(e -> handleLogin());

        Button btnExit = new Button("Thoát");
        btnExit.getStyleClass().add("btn-ghost");
        btnExit.setMaxWidth(Double.MAX_VALUE);
        btnExit.setOnAction(e -> confirmExit());

        card = new VBox(16,
                heading,
                field("Tên đăng nhập", txtUsername),
                field("Mật khẩu", passBox),
                options,
                lblError,
                new VBox(6, btnLogin, btnExit));
        card.getStyleClass().add("login-card");
        card.setMaxWidth(380);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane root = new StackPane(card);
        root.getStyleClass().add("login-root");
        root.setPadding(new Insets(30));


        String saved = prefs.get(PREF_USER, "");
        if (!saved.isEmpty()){
            txtUsername.setText(saved);
            chkRemember.setSelected(true);
        }

        Scene scene = new Scene(root, 440, 610);
        Theme.apply(scene);
        stage.setTitle("Đăng nhập hệ thống");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
        Platform.runLater(() -> (saved.isEmpty() ? txtUsername : txtPassword).requestFocus());
    }


    private Node buildLogo(){
        java.net.URL url = LoginApp.class.getResource("/logo.jpg");
        if (url != null){
            ImageView view = new ImageView(new Image(url.toExternalForm()));
            view.setFitWidth(150);
            view.setPreserveRatio(true);
            view.setSmooth(true);
            return view;
        }
        SVGPath cap = new SVGPath();
        cap.setContent(Theme.CAP_ICON);
        cap.setScaleX(1.6);
        cap.setScaleY(1.6);
        cap.getStyleClass().add("logo-icon");
        StackPane badge = new StackPane(cap);
        badge.getStyleClass().add("logo-badge");
        badge.setMinSize(64, 64);
        badge.setMaxSize(64, 64);
        return badge;
    }

    private VBox field(String label, Node input){
        Label l = new Label(label);
        l.getStyleClass().add("field-label");
        return new VBox(6, l, input);
    }

    private void handleLogin(){
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()){
            showError("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!");
            (username.isEmpty() ? txtUsername : txtPassword).requestFocus();
            return;
        }

        if (username.equals(SAMPLE_USER) && password.equals(SAMPLE_PASS)){
            if (chkRemember.isSelected())
                prefs.put(PREF_USER, username);
            else
                prefs.remove(PREF_USER);

            new TuitionApp(username).start(new Stage());
            stage.close();
        } else{
            txtPassword.clear();
            showError("Sai tên đăng nhập hoặc mật khẩu!");
            (chkShowPass.isSelected() ? txtPasswordPlain : txtPassword).requestFocus();
        }
    }

    private void confirmExit(){
        ButtonType quit = new ButtonType("Thoát", ButtonBar.ButtonData.OK_DONE);
        ButtonType stay = new ButtonType("Ở lại", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Bạn có chắc chắn muốn thoát chương trình?", quit, stay);
        alert.setTitle("Xác nhận");
        alert.setHeaderText(null);
        alert.initOwner(stage);
        Theme.apply(alert);
        if (alert.showAndWait().orElse(stay) == quit)
            Platform.exit();
    }

    private void showError(String message){
        lblError.setText(message);
        lblError.setVisible(true);
        lblError.setManaged(true);
        shake();
    }

    private void hideError(){
        lblError.setVisible(false);
        lblError.setManaged(false);
    }

    private void shake(){
        Timeline t = new Timeline();
        double[] xs = {0, -10, 9, -7, 5, -2, 0};
        for (int i = 0; i < xs.length; i++)
            t.getKeyFrames().add(new KeyFrame(Duration.millis(i * 50),
                    new KeyValue(card.translateXProperty(), xs[i])));
        t.play();
    }
}
