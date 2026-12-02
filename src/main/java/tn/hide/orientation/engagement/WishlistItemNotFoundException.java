package tn.hide.orientation.engagement;

public class WishlistItemNotFoundException extends RuntimeException {

    public WishlistItemNotFoundException(Long itemId) {
        super("Élément introuvable dans votre liste de souhaits.");
    }
}