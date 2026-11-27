import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.scene.image.Image;

import java.io.*;

import java.util.*;

public class GameEngine extends Application  {
    /// Holds active entities and lists of game world objects
    private Player player;
    private ArrayList<Terrain> terrains = new ArrayList<>();
    private ArrayList<Block> blocks = new ArrayList<>();
    private ArrayList<Spike> spikes = new ArrayList<>();
    private ArrayList<Apple> apples = new ArrayList<>();
    /// Tracks keyboard input state flags
    private boolean leftPressed;
    private boolean rightPressed;
    private boolean jumpPressed;
    private boolean spacePressed;
    private boolean onGround;/// Verifies if the player is landing on a solid surface
    /// Defines physical and timing attributes
    private double velocityY;
    private Random random = new Random();
    private long lastSpawnTime = 0;
    /// Stores internal gameplay progression and counter metrics
    private int score = 0;
    private int appleCount = 0;
    private int spikeCount = 0;
    private int collectedApples = 0;
    /// Configures core JavaFX scene graph layout nodes
    private final Pane gameRoot = new Pane();
    private final Pane backgroundRoot = new Pane();
    private final StackPane mainRoot = new StackPane();
    /// Defines environment world and camera viewport dimensions
    private static final int GAME_WIDTH = 960, GAME_HEIGHT = 480;
    private static final int VIEWPORT_WIDTH = 480, VIEWPORT_HEIGHT = 480;
    /// Represents heads-up display (HUD) text components
    private Label scoreLabel;
    private Label spikesLabel;
    private Label applesLabel;

    private boolean spaceReleased = true;/// Controls discrete single-press skill activation
    /// Serves as the main entry point to launch the JavaFX application
    public static void main(String[] args) {
        launch(args);
    }
    @Override
    public void start(Stage stage) throws IOException {
        /// Sets up the game layout and loads the map
        mainRoot.getChildren().addAll(backgroundRoot,gameRoot);
        javafx.scene.image.ImageView bgView = new javafx.scene.image.ImageView(
                new Image(new File("assets/Background(960x480x1).png").toURI().toString())
        );
        backgroundRoot.getChildren().add(bgView);
        reset();
        /// Initializes the viewport scene
        Scene scene = new Scene(mainRoot, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
        /// Manages keyboard press inputs
        scene.setOnKeyPressed(e -> {
            if(e.getCode() == KeyCode.A || e.getCode() == KeyCode.LEFT){
                leftPressed = true;}
            if(e.getCode() == KeyCode.D || e.getCode() == KeyCode.RIGHT){
                rightPressed = true;}
            if(e.getCode() == KeyCode.W || e.getCode() == KeyCode.UP){
                jumpPressed = true;}
            if(e.getCode() == KeyCode.SPACE){
                spacePressed = true;}
        });
        /// Manages keyboard release inputs
        scene.setOnKeyReleased(e -> {
            if(e.getCode() == KeyCode.A || e.getCode() == KeyCode.LEFT){
                leftPressed = false;}
            if(e.getCode() == KeyCode.D || e.getCode() == KeyCode.RIGHT){
                rightPressed = false;}
            if(e.getCode() == KeyCode.W || e.getCode() == KeyCode.UP){
                jumpPressed = false;}
            if(e.getCode() == KeyCode.SPACE){
                spacePressed = false;
                spaceReleased = true;}
        });
        /// Configures and displays the primary window
        stage.setTitle("BBM104 Assignment 3 Platform Game");
        stage.setScene(scene);
        stage.show();
        gameRoot.requestFocus();
        /// Starts the primary game loop
        new GameLoop().start();

    }
    private void reset(){
        try {
            /// Clears the game world and resets camera translation
            gameRoot.getChildren().clear();
            gameRoot.setTranslateX(0);
            backgroundRoot.setTranslateX(0);
            gameRoot.setTranslateY(0);
            /// Initializes UI labels and sets positions on the first run
            if (scoreLabel == null) {
                scoreLabel = new Label("Score: 0");
                scoreLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
                StackPane.setAlignment(scoreLabel, Pos.BOTTOM_LEFT);
                StackPane.setMargin(scoreLabel, new Insets(0, 0, 5, 10));
                mainRoot.getChildren().add(scoreLabel);

                spikesLabel = new Label("Spikes: 0");
                spikesLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
                StackPane.setAlignment(spikesLabel, Pos.BOTTOM_RIGHT);
                StackPane.setMargin(spikesLabel, new Insets(0, 10, 5, 0));
                mainRoot.getChildren().add(spikesLabel);

                applesLabel = new Label("Apples: 0");
                applesLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
                StackPane.setAlignment(applesLabel, Pos.BOTTOM_CENTER);
                StackPane.setMargin(applesLabel, new Insets(0, 0, 5, 0));
                mainRoot.getChildren().add(applesLabel);
            } else {
                /// Resets text values of existing labels on game restart
                scoreLabel.setText("Score: 0");
                spikesLabel.setText("Spikes: 0");
                applesLabel.setText("Apples: 0");
            }
            /// Ensures UI labels stay on top of game objects
            scoreLabel.toFront();
            spikesLabel.toFront();
            applesLabel.toFront();

            /// Resets all game lists and player attributes to default states
            terrains.clear();
            blocks.clear();
            spikes.clear();
            apples.clear();
            velocityY = 0;
            onGround = false;
            score = 0;
            appleCount = 0;
            spikeCount = 0;
            collectedApples = 0;
            leftPressed = false;
            rightPressed = false;
            jumpPressed = false;
            spacePressed = false;
            spaceReleased = true;
            /// Reads map data from file and creates objects dynamically
            BufferedReader reader = new BufferedReader(new FileReader("level.txt"));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.trim().split(",");
                String obj = parts[0].trim();
                if (obj.equals("Terrain")) {
                    Terrain t = new Terrain();
                    double x = Double.parseDouble(parts[1].trim());
                    double y = Double.parseDouble(parts[2].trim());
                    t.setLayoutX(x);
                    t.setLayoutY(y);
                    gameRoot.getChildren().add(t);
                    terrains.add(t);
                }
                if (obj.equals("Player")) {
                    player= new Player();
                    double x = Double.parseDouble(parts[1].trim());
                    double y = Double.parseDouble(parts[2].trim());
                    player.setLayoutX(x);
                    player.setLayoutY(y);
                    gameRoot.getChildren().add(player);


                }
                if (obj.equals("Block")) {
                    Block b = new Block();
                    double x = Double.parseDouble(parts[1].trim());
                    double y = Double.parseDouble(parts[2].trim());
                    b.setLayoutX(x);
                    b.setLayoutY(y);
                    gameRoot.getChildren().add(b);
                    blocks.add(b);
                }
            }
            reader.close();
            /// Spawns initial items and synchronizes the spawn timer
            spawn();
            lastSpawnTime = System.currentTimeMillis();
        } catch (Exception e) {

        }
    }
    private boolean isInvalid(GameObject obj) {
        /// Checks if the object goes outside the game world boundaries
        if(obj.getLayoutX() < 0 || obj.getLayoutY() < 0 || (obj.getLayoutX() + obj.getObjectWidth()) > GAME_WIDTH ||
                ( obj.getLayoutY() + obj.getObjectHeight()) > GAME_HEIGHT){
            return true;
        }
        /// Checks for collisions with any terrain platform
        for(Terrain value:terrains){
            if (obj.getBoundsInParent().intersects(value.getBoundsInParent())) return true;
        }
        /// Checks for collisions with any solid block
        for(Block value:blocks){
            if (obj.getBoundsInParent().intersects(value.getBoundsInParent())) return true;
        }
        return false;
    }
    private void spawn() {
        int spawnedApples=0;
        /// Loops until 2 apples are placed in valid positions
        while(spawnedApples<2){
            Apple newApple=new Apple();
            /// Generates random coordinates within the game world bounds
            double randomX = Math.random() * (GAME_WIDTH - newApple.getObjectWidth());
            double randomY = Math.random() * (GAME_HEIGHT - newApple.getObjectHeight());
            newApple.setLayoutX(randomX);
            newApple.setLayoutY(randomY);
            /// Skips the position if it intersects with solid objects
            if(isInvalid(newApple)){
                continue;
            }
            spawnedApples++;
            gameRoot.getChildren().add(newApple);
            apples.add(newApple);
            appleCount++;
        }
        int spawnedSpikes=0;
        /// Loops until 1 spike is successfully placed on a platform
        if (!terrains.isEmpty() || !blocks.isEmpty()){
            while(spawnedSpikes<1){
                Spike newSpike = new Spike();
                double spikeX = 0;
                double spikeY = 0;
                /// Selects a random terrain and positions the spike on top of it
                if (!terrains.isEmpty() && (blocks.isEmpty() || Math.random() < 0.5)) {
                    int randomIndex = (int) (Math.random() * terrains.size());
                    Terrain targetTerrain = terrains.get(randomIndex);
                    if (targetTerrain.getLayoutY() < newSpike.getObjectHeight() + 10) {
                        continue;
                    }
                    spikeX = targetTerrain.getLayoutX() + (Math.random() * (targetTerrain.getObjectWidth() - newSpike.getObjectWidth()));
                    spikeY = targetTerrain.getLayoutY() - newSpike.getObjectHeight() -0.1;
                } /// Selects a random block and positions the spike on top of it
                else if (!blocks.isEmpty()) {
                    int randomIndex = (int) (Math.random() * blocks.size());
                    Block targetBlock = blocks.get(randomIndex);
                    if (targetBlock.getLayoutY() < newSpike.getObjectHeight() + 10) {
                        continue;
                    }
                    spikeX = targetBlock.getLayoutX() + (Math.random() * (targetBlock.getObjectWidth() - newSpike.getObjectWidth()));
                    spikeY = targetBlock.getLayoutY() - newSpike.getObjectHeight() -0.1;
                }
                newSpike.setLayoutX(spikeX);
                newSpike.setLayoutY(spikeY);
                /// Rejects the position if it fails boundary or collision checks
                if (isInvalid(newSpike)) {
                    continue;
                }
                boolean spaceIsEnough = true;
                /// Checks for sufficient vertical space above the spike for the player
                for (Terrain t : terrains) {
                    if (spikeX + newSpike.getObjectWidth() > t.getLayoutX() && spikeX < t.getLayoutX() + t.getObjectWidth()) {
                        if (t.getLayoutY() + t.getObjectHeight() <= spikeY && spikeY - (t.getLayoutY() + t.getObjectHeight()) < 45) {
                            spaceIsEnough = false;
                            break;
                        }
                    }
                }
                for (Block b : blocks) {
                    if (spikeX + newSpike.getObjectWidth() > b.getLayoutX() && spikeX < b.getLayoutX() + b.getObjectWidth()) {
                        if (b.getLayoutY() + b.getObjectHeight() <= spikeY && spikeY - (b.getLayoutY() + b.getObjectHeight()) < 45) {
                            spaceIsEnough = false;
                            break;
                        }
                    }
                }
                /// Cancels the placement if the vertical clearance is not enough
                if (!spaceIsEnough) {
                    continue;
                }
                gameRoot.getChildren().add(newSpike);
                spikes.add(newSpike);
                spawnedSpikes++;
                spikeCount++;

            }
        }
        /// Updates UI labels with current counts
        if (applesLabel != null) {
            applesLabel.setText("Apples: " + apples.size());
        }
        if (spikesLabel != null) {
            spikesLabel.setText("Spikes: " + spikes.size());
        }
    }
    private void update() {
        if(player == null) return;
        /// Updates all sub-instances of GameObject present in the game world
        for (javafx.scene.Node node : gameRoot.getChildren()) {
            if (node instanceof GameObject) {
                ((GameObject) node).update();
            }
        }
        handlePlayerMovement();
        handleCollisionsAndGameplay();
        updateCamera();
        handleSpikeDestroyerSkill();
    }

    private class GameLoop extends AnimationTimer {
        @Override
        public void handle(long now) {
            update();/// Executes the game logic update on every single frame
        }
    }
    private void handlePlayerMovement() {
        /// Moves the player left and reverts the position if a collision occurs
        if(leftPressed){
            player.setScaleX(-1);
            player.setLayoutX(player.getLayoutX() - 1);
            if(isInvalid(player)){
                player.setLayoutX(player.getLayoutX() + 1);
            }
        }
        /// Moves the player right and reverts the position if a collision occurs
        if(rightPressed){
            player.setScaleX(1);
            player.setLayoutX(player.getLayoutX() + 1);
            if(isInvalid(player)){
                player.setLayoutX(player.getLayoutX() - 1);
            }
        }
        /// Applies gravity acceleration and computes vertical movement
        velocityY+=0.1;
        player.setLayoutY(player.getLayoutY() + velocityY);
        /// Handles vertical collision checks with platforms and blocks
        if(isInvalid(player)){
            player.setLayoutY(player.getLayoutY() - velocityY);
            if (velocityY > 0) {
                onGround = true;/// Sets landing state on a solid surface
                velocityY = 0;
            } else {
                velocityY = 0;
            }
        }else{
            if (velocityY > 0.1) {
                onGround = false;/// Updates state during free fall
            }
        }
        /// Triggers jump impulse if the player is grounded and jump key is pressed
        if (jumpPressed && onGround) {
            velocityY = -3.5;
            onGround = false;
        }
    }
    private void handleCollisionsAndGameplay() {
        /// Checks for lethal collisions with spikes to reset the game state
        for(Spike value:spikes){
            if(value.getBoundsInParent().intersects(player.getBoundsInParent())){
                reset();
                return;
            }
        }
        /// Collects all intersecting apples within the current frame into a temporary list
        ArrayList<Apple> hitApples = new ArrayList<>();
        for (Apple apple : apples) {
            if (apple.getBoundsInParent().intersects(player.getBoundsInParent())) {
                hitApples.add(apple);
            }
        }
        /// Processes collected apples, updates score, and removes a random spike every 2 apples
        if (!hitApples.isEmpty()) {
            for (Apple collectedApple : hitApples) {
                gameRoot.getChildren().remove(collectedApple);
                apples.remove(collectedApple);
                collectedApples++;
                if (collectedApples == 2) {
                    score++;
                    collectedApples = 0;
                    if (!spikes.isEmpty()) {
                        int randomIndex = (int) (Math.random() * spikes.size());
                        Spike randomSpike = spikes.get(randomIndex);
                        gameRoot.getChildren().remove(randomSpike);
                        spikes.remove(randomSpike);
                    }
                }
            }
            /// Updates all UI HUD text readouts
            scoreLabel.setText("Score: " + score);
            applesLabel.setText("Apples: " + apples.size());
            spikesLabel.setText("Spikes: " + spikes.size());
        }
        /// Handles regular dynamic item spawning every 3 seconds
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastSpawnTime >= 3000) {
            spawn();
            lastSpawnTime = currentTime;
            applesLabel.setText("Apples: " + apples.size());
            spikesLabel.setText("Spikes: " + spikes.size());
        }

    }
    private void updateCamera() {
        /// Centers camera on player
        double cameraX = -player.getLayoutX() + (VIEWPORT_WIDTH / 2);
        if (cameraX > 0) cameraX = 0;
        double maxScroll = -(GAME_WIDTH - VIEWPORT_WIDTH);
        if (cameraX < maxScroll) cameraX = maxScroll;
        gameRoot.setTranslateX(cameraX);
        backgroundRoot.setTranslateX(cameraX);
    }
    private void handleSpikeDestroyerSkill() {
        /// Activates spike destroyer skill based on sufficient score and key release state
        if(spacePressed && spaceReleased && score>=5){
            if(!spikes.isEmpty()) {
                Spike closestSpike = null;
                double minDistance = Double.MAX_VALUE;
                /// Finds the closest spike to the player
                for (Spike s : spikes) {
                    double deltaX = s.getLayoutX() - player.getLayoutX();
                    double deltaY = s.getLayoutY() - player.getLayoutY();
                    double distance = Math.sqrt((deltaX * deltaX) + (deltaY * deltaY));
                    if (distance < minDistance) {
                        minDistance = distance;
                        closestSpike = s;
                    }
                }
                /// Deletes the closest spike from the world and deducts score points
                if (closestSpike != null) {
                    gameRoot.getChildren().remove(closestSpike);
                    spikes.remove(closestSpike);
                    score -= 5;
                    scoreLabel.setText("Score: " + score);
                    spikesLabel.setText("Spikes: " + spikes.size());
                    spaceReleased=false;
                }
            }
        }
    }

}

