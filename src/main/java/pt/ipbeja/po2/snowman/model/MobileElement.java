/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.model;

public abstract class MobileElement {
    private static final long serialVersionUID = 1L;
    private Position position;

    public MobileElement(Position position) {
        this.position = position;
    }

    public Position getPosition(){
        return position;
    }

    public void setPosition(Position position){
        this.position = position;
    }
}
