public class Apple extends GameObject {
    /// Passes the image path, visual dimensions, and frame counts of the apple to the parent constructor
    public Apple() {
        super("assets/Apple(16x18x17).png", 16, 18);
    }
    @Override
    public void update() {
        /// Triggers the dynamic spinning/shining animation behavior on every single frame
        animate(17, 5);
    }
}
