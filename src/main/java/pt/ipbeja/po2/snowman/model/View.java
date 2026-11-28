/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.model;

public interface View {
    void update(GameState state);
    boolean showSnowmanCompletionDialog();
    void showGameCompletedDialog();
    void showErrorDialog(String title, String message);
    void showInfoDialog(String title, String message);
    void notifySnowmanCompletion();
}


