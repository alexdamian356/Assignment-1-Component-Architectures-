package assignment1;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class Exercise33_06Client extends Application {
    private final TextField tfName = new TextField();
    private final TextField tfStreet = new TextField();
    private final TextField tfCity = new TextField();
    private final TextField tfState = new TextField();
    private final TextField tfZip = new TextField();

    private final Button btAdd = new Button("Add");
    private final Button btFirst = new Button("First");
    private final Button btNext = new Button("Next");
    private final Button btPrevious = new Button("Previous");
    private final Button btLast = new Button("Last");
    private final Label lblStatus = new Label("Starting client...");

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    @Override
    public void start(Stage primaryStage) {
        GridPane pane = new GridPane();
        pane.setHgap(8);
        pane.setVgap(10);
        pane.setPadding(new Insets(16));

        pane.add(new Label("Name"), 0, 0);
        pane.add(tfName, 1, 0, 4, 1);
        pane.add(new Label("Street"), 0, 1);
        pane.add(tfStreet, 1, 1, 4, 1);
        pane.add(new Label("City"), 0, 2);

        HBox location = new HBox(6, tfCity, new Label("State"), tfState,
                new Label("Zip"), tfZip);
        location.setAlignment(Pos.CENTER_LEFT);
        pane.add(location, 1, 2);

        HBox buttons = new HBox(8, btFirst, btNext, btPrevious, btLast);
        pane.add(btAdd, 1, 3);
        pane.add(buttons, 1, 4);
        pane.add(lblStatus, 0, 5, 5, 1);

        tfName.setPrefColumnCount(22);
        tfStreet.setPrefColumnCount(22);
        tfCity.setPrefColumnCount(12);
        tfState.setPrefColumnCount(3);
        tfZip.setPrefColumnCount(8);

        btAdd.setOnAction(event -> addAddress());
        btFirst.setOnAction(event -> requestAddress("FIRST"));
        btNext.setOnAction(event -> requestAddress("NEXT"));
        btPrevious.setOnAction(event -> requestAddress("PREVIOUS"));
        btLast.setOnAction(event -> requestAddress("LAST"));

        pane.setAlignment(Pos.CENTER);
        primaryStage.setTitle("Address Book Client");
        primaryStage.setScene(new Scene(pane));
        primaryStage.show();

        connectToServer();
    }

    private void connectToServer() {
        try {
            socket = new Socket("localhost", Exercise33_06Server.PORT);
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());
            lblStatus.setText("Connected to address server.");
            requestAddress("FIRST");
        } catch (IOException e) {
            disableControls();
            closeConnection();
            lblStatus.setText("Could not connect to server: " + e.getMessage()
                    + ". Start Exercise33_06Server and restart the client.");
        }
    }

    private void addAddress() {
        String name = tfName.getText().trim();
        String street = tfStreet.getText().trim();
        String city = tfCity.getText().trim();
        String state = tfState.getText().trim();
        String zip = tfZip.getText().trim();

        if (name.isEmpty() || street.isEmpty() || city.isEmpty()
                || state.isEmpty() || zip.isEmpty()) {
            lblStatus.setText("Enter a value for every address field.");
            return;
        }

        requestAddress("ADD", new StudentAddress(name, street, city, state, zip));
    }

    private void requestAddress(String command) {
        requestAddress(command, null);
    }

    private void requestAddress(String command, StudentAddress address) {
        if (out == null || in == null) {
            lblStatus.setText("Not connected to the address server.");
            return;
        }

        try {
            out.writeUTF(command);
            if (address != null) {
                out.writeObject(address);
            }
            out.flush();

            Object response = in.readObject();
            if (response != null && !(response instanceof StudentAddress)) {
                throw new IOException("Server returned an unexpected response.");
            }

            StudentAddress selected = (StudentAddress) response;
            displayAddress(selected);
            if (selected == null) {
                lblStatus.setText("No addresses saved yet. Enter one and select Add.");
            } else if ("ADD".equals(command)) {
                lblStatus.setText("Address added.");
            } else {
                lblStatus.setText("Address displayed.");
            }
        } catch (IOException | ClassNotFoundException e) {
            disableControls();
            closeConnection();
            lblStatus.setText("Server communication failed: " + e.getMessage());
        }
    }

    private void displayAddress(StudentAddress address) {
        if (address == null) {
            tfName.clear();
            tfStreet.clear();
            tfCity.clear();
            tfState.clear();
            tfZip.clear();
            return;
        }

        tfName.setText(address.getName());
        tfStreet.setText(address.getStreet());
        tfCity.setText(address.getCity());
        tfState.setText(address.getState());
        tfZip.setText(address.getZip());
    }

    private void disableControls() {
        btAdd.setDisable(true);
        btFirst.setDisable(true);
        btNext.setDisable(true);
        btPrevious.setDisable(true);
        btLast.setDisable(true);
    }

    private void closeConnection() {
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException e) {
                System.err.println("Could not close server connection: " + e.getMessage());
            }
        }
    }

    @Override
    public void stop() {
        closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
