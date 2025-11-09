package Lab4;

import javafx.scene.control.Alert;

public class Utils {
	    public static void showError(String msg) {
	        Alert alert = new Alert(Alert.AlertType.ERROR);
	        alert.setTitle("Помилка");
	        alert.setContentText(msg);
	        alert.show();
	    }
}
