package windows;

public class MainNavigator {
    public MainNavigator() {
        showLogin();
    }

    public void showLogin() {
        new LoginWindow(this);
    }

    public void showGrades() {
        new GradesWindow();
    }

    public void setAction(String actionRoute) {
        // Comparar Strings con == es un problema: == compara las referencias (si son
        // el mismo objeto en memoria), no el contenido. Dos Strings con el mismo texto
        // pueden ser objetos distintos (por ejemplo, si vienen de new String(...), de
        // un campo de texto o de una concatenacion) y == daria false. Con equals()
        // se compara el texto, que es lo que queremos.
        if ("login".equals(actionRoute)) {
            showLogin();
        } else if ("grades".equals(actionRoute)) {
            showGrades();
        }
    }
}
