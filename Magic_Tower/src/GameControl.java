import java.util.Scanner;
import java.util.Random;

public class GameControl {
    GameData gameData;
    Menu menu;
    GUI gui;
    Random random;

    GameControl(GameData gameData, Menu menu, GUI gui) {
        this.gameData = gameData;
        this.menu = menu;
        this.gui = gui;
        this.random = new Random();
    }

    void gameStart() {
        Scanner keyboardInput = new Scanner(System.in);
        while (true) {
            String input = keyboardInput.next();
            if (input.length() != 1 || (input.charAt(0) != 'a' && input.charAt(0) != 's' && input.charAt(0) != 'd'
                    && input.charAt(0) != 'w' && input.charAt(0) != '0')) {
                System.out.println("Wrong Input.");
                continue;
            }
            if (input.charAt(0) == '0')
                menu.enterMenu();
            else
                handleInput(input.charAt(0));
            gameData.printMap();
            gui.refreshGUI();
        }
    }

    public void generateStarRandomly() {
        if (random.nextDouble() < 0.99) {
            int starX, starY;
            do {
                starX = random.nextInt(gameData.H);
                starY = random.nextInt(gameData.W);
            } while (gameData.map[gameData.currentLevel][starX][starY] != 1);

            gameData.map[gameData.currentLevel][starX][starY] = 10;
            System.out.println("A star has appeared on this level!");
        }
    }

    void handleInput(char inC) {
        int tX = gameData.pX;
        int tY = gameData.pY;


        switch(inC) {
            case 'a': tY--; break;
            case 's': tX++; break;
            case 'd': tY++; break;
            case 'w': tX--; break;
        }


        if (tX < 0 || tX >= gameData.H || tY < 0 || tY >= gameData.W) {
            System.out.println("Cannot move outside the map!");
            return;
        }

        if (gameData.map[gameData.currentLevel][tX][tY] == 10) {
            int duration = random.nextInt(3) + 1;
            gameData.setStarEffect(duration);
            moveHero(tX, tY);
            System.out.println("You got a star! Immune to monsters for " + duration + " levels!");
        } else if (gameData.map[gameData.currentLevel][tX][tY] == 2) {
            gameData.keyNum++;
            moveHero(tX, tY);
        } else if (gameData.map[gameData.currentLevel][tX][tY] == 3 && gameData.keyNum > 0) {
            gameData.keyNum--;
            moveHero(tX, tY);
        } else if (gameData.map[gameData.currentLevel][tX][tY] == 4) {
            gameData.map[gameData.currentLevel][gameData.pX][gameData.pY] = 1;
            gameData.currentLevel++;
            gameData.decreaseStarDuration();
            generateStarRandomly();
            for (int i = 0; i < gameData.H; i++)
                for (int j = 0; j < gameData.W; j++)
                    if (gameData.map[gameData.currentLevel][i][j] == 6) {
                        gameData.pX = i;
                        gameData.pY = j;
                    }
        } else if (gameData.map[gameData.currentLevel][tX][tY] == 5) {
            System.out.print("You Win!!");
            System.exit(0);
        } else if (gameData.map[gameData.currentLevel][tX][tY] > 10) {
            gameData.heroHealth += gameData.map[gameData.currentLevel][tX][tY];
            moveHero(tX, tY);
        } else if (gameData.map[gameData.currentLevel][tX][tY] == 1) {
            moveHero(tX, tY);
        } else if (gameData.map[gameData.currentLevel][tX][tY] < 0) {
            if (gameData.hasStar) {
                System.out.println("Star protected you from the monster! (" +
                        gameData.starDuration + " levels remaining)");
                moveHero(tX, tY);
            } else if (gameData.map[gameData.currentLevel][tX][tY] + gameData.heroHealth <= 0) {
                System.out.print("That monster has " +
                        Integer.toString(-gameData.map[gameData.currentLevel][tX][tY]) +
                        " power, You Lose!!");
                System.exit(0);
            } else {
                gameData.heroHealth += gameData.map[gameData.currentLevel][tX][tY];
                moveHero(tX, tY);
            }
        }
    }

    public void addStarWithFixedDuration(int duration) {
        gameData.setStarEffect(duration);
        System.out.println("You received a star! Immune to monsters for " + duration + " levels!");
    }

    void moveHero(int tX, int tY) {
        gameData.map[gameData.currentLevel][gameData.pX][gameData.pY] = 1;
        gameData.map[gameData.currentLevel][tX][tY] = 6;
        gameData.pX = tX;
        gameData.pY = tY;
    }
}