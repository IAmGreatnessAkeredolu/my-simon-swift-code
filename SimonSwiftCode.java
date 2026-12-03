import swiftbot.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class SimonSwiftCode {
	static SwiftBotAPI swiftBot;
	
	static final String[] COLOURS = {"Red", "Green", "Blue", "Yellow"};
	static final Underlight[] LEDS = {Underlight.FRONT_LEFT, Underlight.FRONT_RIGHT, Underlight.BACK_LEFT, Underlight.BACK_RIGHT};
	static final int[][] RGB_VALUES = {new int[]{255, 0, 0}, new int[]{0, 255, 0}, new int[]{0, 0, 255}, new int[]{255, 255, 0}};
	static final Button[] BUTTONS = {Button.A, Button.B, Button.X, Button.Y};
	
	public static void main(String[] args) {
		try {
			swiftBot = SwiftBotAPI.INSTANCE;
		} catch (Exception e) 
		{
			System.out.println("Could not connect to SwiftBot.");
			return;
		}
		
		System.out.println("SwiftBot connected!");
		
		Scanner scanner = new Scanner(System.in);
		List<Integer> sequence = new ArrayList<>();
		Random random = new Random();
		int score = 0;
		int round = 1;
		boolean gameActive = true;
		boolean playerQuit = false;
		String endMessage = "";
		
		while (gameActive) {
				System.out.println("\n--- Round: " + round + " | Score: " + score + " ---");
				int nextColour = random.nextInt(COLOURS.length);
				sequence.add(nextColour);
				playSequence(sequence);
				
				boolean passedRound = checkPlayerSequence(sequence);
				if (passedRound) {
						score++;
						System.out.println("Correct! Score is now: " + score);
						
						if (round % 5 == 0) {
								playerQuit = promptQuitOrContinue(scanner);
								if (playerQuit) {
										endMessage = "See you again champ!";
										gameActive = false;
								} else {
										round++;
								}
						} else {
								round++;
						}
				} else {
						endMessage = "Game Over!";
						gameActive = false;
				}
		}
		
		if (score >= 5) {
			celebrationDive(score, random);
		}
		
		System.out.println("\n" + endMessage);
		System.out.println("Final Round: " + round + " | Final Score: " + score);
		scanner.close();
	}
	
	
	public static void blinkColour(int index) {
		try {
			swiftBot.setUnderlight(LEDS[index], RGB_VALUES[index]);
			Thread.sleep(600);
			swiftBot.disableUnderlights();
			Thread.sleep(200);
		} catch (Exception e) {
			System.out.println("Error blinking LED: " + e.getMessage());
		}
	}
	
	public static void blinkAllColoursRandomly(Random random) {
			List<Integer> order = new ArrayList<>();
			for (int i = 0; i < COLOURS.length; i++) {
					order.add(i);
			}
			
			for (int i = order.size() - 1; i > 0; i--) {
					int j = random.nextInt(i + 1);
					int temp = order.get(i);
					order.set(i, order.get(j));
					order.set(j, temp);
			}
			
			for (int colourIndex : order) {
					blinkColour(colourIndex);
			}
	}
	
	// Code for the Celebration Dive function
	public static void celebrationDive(int score, Random random) {
			int speed = calculateCelebrationSpeed(score);
			System.out.println("\nCelebration Dive! Speed: " + speed);
			
			blinkAllColoursRandomly(random);
			
			int armDurationMs = getArmDurationMs(speed);
			int turnDurationMs = 650;
			
			try {
					swiftBot.move(speed,speed, armDurationMs);
					Thread.sleep(250);
					
					swiftBot.move(speed, -speed, turnDurationMs);
					Thread.sleep(250);
					
					swiftBot.move(speed, speed, armDurationMs);
					Thread.sleep(250);
			} catch (Exception e) {
					System.out.println("Error during celebration dive: " + e.getMessage());
			} finally {
					try {
							swiftBot.disableUnderlights();
					} catch (Exception ignored) {
					}
			}
			
			blinkAllColoursRandomly(random);
	}
	
	public static void playSequence(List<Integer> sequence) {
		for (int i = 0; i < sequence.size(); i++) {
				int colourIndex = sequence.get(i);
				System.out.println("Sequence step " + (i + 1) + ": " + COLOURS[colourIndex]);
				blinkColour(colourIndex);
		}
	}
	
	public static int waitForPlayerColour() {
			final int[] pressedIndex = {-1};
			
			try {
					swiftBot.disableAllButtons();
					
					for (int i = 0; i < BUTTONS.length; i++) {
							final int colourIndex = i;
							swiftBot.enableButton(BUTTONS[i], () -> {
									if (pressedIndex[0] == -1) {
											pressedIndex[0] = colourIndex;
											swiftBot.disableAllButtons();
									}
							});
					}
					
					while (pressedIndex[0] == -1) {
							Thread.sleep(100);
					}
			} catch (Exception e) {
					System.out.println("Error reading button press: " + e.getMessage());
			} finally {
					try {
							swiftBot.disableAllButtons();
					} catch (Exception ignored) {
					}
			}
			
			return pressedIndex[0];
	}
	
	public static boolean checkPlayerSequence(List<Integer> sequence) {
		System.out.println("Your turn! Press the button for the sequence...");
		
		for (int step = 0; step < sequence.size(); step++) {
				int expectedIndex = sequence.get(step);
				int actualIndex = waitForPlayerColour();
				
				if (actualIndex == -1) {
						return false;
				}
				
				System.out.println("Step " + (step + 1) + "-> You pressed " + BUTTONS[actualIndex] + " (" + COLOURS[actualIndex] + ")");
				
				if (actualIndex != expectedIndex) {
						return false;
				}
		}
		
		return true;
	}
	
	public static boolean promptQuitOrContinue(Scanner scanner) {
			while (true) {
					System.out.println("You completed a 5-round milestone! Type 'c' to continue or 'q' to quit: ");
					String choice = scanner.nextLine().trim().toLowerCase();
					
					if (choice.equals("c") || choice.equals("continue")) {
							return false;
					} else if (choice.equals("q") || choice.equals("quit")) {
							return true;
					} else {
							System.out.println("Invalid input. Please enter 'c' to continue or 'q' to quit.");
					}
			}
	}
	
	public static int calculateCelebrationSpeed(int score) {
			if (score < 5) {
					return 40;
			} else if (score >= 10) {
					return 100;
			} else {
					return score * 10;
			}
	}
	
	public static int getArmDurationMs(int speed) {
		int msAt50 = 1200;
		int msAt100 = 700;
		
		if (speed <= 50) {
				return msAt50;
		}
		if (speed >= 100) {
				return msAt100;
		}
		
		double ratio = (speed - 50.0) / (100.0 - 50.0);
		return (int) Math.round(msAt50 + ratio * (msAt100 - msAt50));
	}
}


