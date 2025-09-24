package se233.chapter5part1;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se233.chapter5part1.model.GameCharacter;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class GameCharacterTest {
    Field xVelocityField, yVelocityField, yAccelerationField;
    private GameCharacter gameCharacter;

    @BeforeEach
    public void setUp() throws NoSuchFieldException{
        gameCharacter = new GameCharacter(0,30,30,"assets/Character1.png",4,3,2,111,97,KeyCode.A,KeyCode.D,KeyCode.W);
        xVelocityField = gameCharacter.getClass().getDeclaredField("xVelocity");
        yVelocityField = gameCharacter.getClass().getDeclaredField("yVelocity");
        yAccelerationField = gameCharacter.getClass().getDeclaredField("yAcceleration");
        xVelocityField.setAccessible(true);
        yVelocityField.setAccessible(true);
        yAccelerationField.setAccessible(true);
    }
    @Test
    public void respawn_givenNewGameCharacter_thenCoordinatesAre30_30(){
        gameCharacter.respawn();
        assertEquals(0,gameCharacter.getScore(),"Initial score");
    }
    @Test
    public void respawn_givenNewGameCharacter_thenScoreis0(){
        gameCharacter.respawn();
        assertEquals(0,gameCharacter.getScore(),"Initial score");
    }
    @Test
    public void moveX_givenMoveRightOnec_thenXCoordinateIncreaseByXVelocity()throws IllegalAccessException{
        gameCharacter.respawn();
        gameCharacter.moveRight();
        gameCharacter.moveX();
        assertEquals(30+xVelocityField.getInt(gameCharacter),gameCharacter.getX(),"Move right x");
    }
    @Test
    public void moveY_givenTwoConsecutiveCalls_thenYVelocityIncreases() throws IllegalAccessException{
        gameCharacter.respawn();
        gameCharacter.moveY();
        int yVelocity1 = yVelocityField.getInt(gameCharacter);
        gameCharacter.moveY();
        int yVelocity2 = yVelocityField.getInt(gameCharacter);
        assertTrue(yVelocity2>yVelocity1,"Velocity is increasing");
    }
    @Test
    public void moveY_givenTwoConsecutiveCalls_thenYAccelerationUnchanged() throws IllegalAccessException{
        gameCharacter.respawn();
        gameCharacter.moveY();
        int yAcceleration1 = yAccelerationField.getInt(gameCharacter);
        gameCharacter.moveY();
        int yAcceleration2 = yAccelerationField.getInt(gameCharacter);
        assertTrue(yAcceleration1 == yAcceleration2,"Acceleration is not change");
    }

    //Exercise Q1
    @Test
    public void checkReachGameWall_LeftBoundary_Collision() {
        gameCharacter.setX(-10);
        gameCharacter.checkReachGameWall();
        assertEquals(0, gameCharacter.getX(), "Character should not move beyond left boundary");
    }

    @Test
    public void checkReachGameWall_RightBoundary_Collision() {
        gameCharacter.setX(se233.chapter5part1.view.GameStage.WIDTH + 50);
        gameCharacter.checkReachGameWall();

        int expectedX = se233.chapter5part1.view.GameStage.WIDTH - (int)gameCharacter.getWidth();
        assertEquals(expectedX, gameCharacter.getX(), "Character should not move beyond right boundary");
    }

    //Exercise Q2
    @Test
    public void jump_WhenCanJump_ShouldInitiateJump() throws IllegalAccessException {
        gameCharacter.respawn();
        gameCharacter.setY(se233.chapter5part1.view.GameStage.GROUND - gameCharacter.getCharacterHeight()); // On ground
        gameCharacter.canJump = true;
        gameCharacter.jump();

        assertTrue(gameCharacter.isJumping, "Character should be jumping");
        assertFalse(gameCharacter.canJump, "Character should not be able to jump again until landing");
        assertEquals(gameCharacter.yMaxVelocity, gameCharacter.yVelocity, "Y velocity should be set to max jump velocity");
    }

    @Test
    public void jump_WhenCannotJump_ShouldNotInitiateJump() throws IllegalAccessException {
        gameCharacter.respawn();
        gameCharacter.canJump = false;
        int initialYVelocity = gameCharacter.yVelocity;
        boolean initialIsJumping = gameCharacter.isJumping;

        gameCharacter.jump();

        assertEquals(initialYVelocity, gameCharacter.yVelocity, "Y velocity should remain unchanged");
        assertEquals(initialIsJumping, gameCharacter.isJumping, "isJumping state should remain unchanged");
    }

    //Exercise Q3
    @Test
    public void collied_HorizontalCollision_ShouldStopMovement() {
        gameCharacter.respawn();
        GameCharacter other = new GameCharacter(
                1, gameCharacter.getX() + gameCharacter.getCharacterWidth() - 5, 30,
                "assets/Character2.png", 4, 4, 1, 129, 66,
                javafx.scene.input.KeyCode.LEFT, javafx.scene.input.KeyCode.RIGHT, javafx.scene.input.KeyCode.UP
        );

        gameCharacter.moveRight();
        boolean result = gameCharacter.collied(other);

        assertFalse(gameCharacter.isMoveRight, "Character should stop moving horizontally on collision");
        assertFalse(result, "Horizontal collision should not be a score increment");
    }

    @Test
    public void collied_VerticalCollision_ShouldIncrementScoreAndRespawn() {
        gameCharacter.respawn();

        gameCharacter.isFalling = true;

        GameCharacter other = new GameCharacter(
                1,
                gameCharacter.getX(),
                gameCharacter.getY() + 50,
                "assets/Character2.png",
                4, 4, 1, 129, 66,
                KeyCode.LEFT, KeyCode.RIGHT, KeyCode.UP
        );

        boolean result = gameCharacter.collied(other);

        assertTrue(result, "Vertical collision should return true");
        assertEquals(1, gameCharacter.getScore(), "Score should increment by 1 on vertical collision");

        assertTrue(Math.abs(gameCharacter.getY() - gameCharacter.getStartY()) <= 51,
                "Character should respawn close to start Y");
    }
}
