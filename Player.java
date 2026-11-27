public class Player extends GameObject{
    /// Passes the image path, visual dimensions, and frame counts of the player to the parent constructor
    public Player() {
        super("assets/Player(22x26x11).png", 22, 26);
    }
    @Override
    public void update() {
        /// Triggers the player's walking/running animation frames on every single frame
        animate(11, 5);
    }
}
