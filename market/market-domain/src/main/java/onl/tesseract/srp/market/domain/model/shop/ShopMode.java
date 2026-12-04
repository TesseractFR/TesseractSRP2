package onl.tesseract.srp.market.domain.model.shop;

/** Ce que fait un shop : il vend son item aux joueurs, ou il le leur rachète. Un shop ne fait qu'une des deux. */
public enum ShopMode {
    /** Le shop vend : les joueurs y achètent l'item, pris dans le coffre. */
    SELLING,
    /** Le shop achète : les joueurs y vendent l'item, déposé dans le coffre. */
    BUYING;

    /** @return l'autre mode, quand le propriétaire bascule son shop */
    public ShopMode getOpposite() {
        return this == SELLING ? BUYING : SELLING;
    }
}
