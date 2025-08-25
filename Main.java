package com.example.algorithm;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class Main extends Application {

    public static int toCity = 0;
    public static int fromCity = 0;
    public static int numOfCities = 0;
    public static String[] city;
    public static String[][] next;
    public static String input = "";
    public static String destination;
    public static String startingCity = "";
    public static int[][] table;
    public static int d = 0;
    private VBox loadPane;
    private VBox costPane;
    private VBox tablePane;
    private VBox altPathsPane;
    private StackPane mainStack;

    @Override
    public void start(Stage primaryStage) {

        // Fonts & colors
        Font titleFont = Font.font("Arial", FontWeight.BOLD, 26);
        Font buttonFont = Font.font("Arial", FontWeight.SEMI_BOLD, 18);


        Button btnLoadScreen = new Button(" Load Cities");
        btnLoadScreen.setFont(buttonFont);
        btnLoadScreen.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 10 20;");

        Button btnCostScreen = new Button(" Cost & Path");
        btnCostScreen.setFont(buttonFont);
        btnCostScreen.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-padding: 10 20;");

        Button btnTableScreen = new Button(" Cost Table");
        btnTableScreen.setFont(buttonFont);
        btnTableScreen.setStyle("-fx-background-color: #FF5722; -fx-text-fill: white; -fx-padding: 10 20;");

        Button btnAltScreen = new Button(" Alt Paths");
        btnAltScreen.setFont(buttonFont);
        btnAltScreen.setStyle("-fx-background-color: #9C27B0; -fx-text-fill: white; -fx-padding: 10 20;");

        VBox sidebar = new VBox(15, btnLoadScreen, btnCostScreen, btnTableScreen, btnAltScreen);
        sidebar.setStyle("-fx-background-color: #222;");
        sidebar.setPadding(new Insets(30));
        sidebar.setPrefWidth(180);

        // --- Screen 1: Load File & City Selection ---
        Label startCity = new Label("Start City:");
        startCity.setFont(titleFont);
        startCity.setTextFill(Color.DARKSLATEGRAY);

        Label endCity = new Label("End City:");
        endCity.setFont(titleFont);
        endCity.setTextFill(Color.DARKSLATEGRAY);

        ComboBox<String> start = new ComboBox<>();
        start.setPrefWidth(220);
        start.setPrefHeight(45);

        ComboBox<String> end = new ComboBox<>();
        end.setPrefWidth(220);
        end.setPrefHeight(45);

        Button chooseFileButton = new Button("Select File");
        chooseFileButton.setFont(buttonFont);
        chooseFileButton.setStyle("-fx-background-color: #00897B; -fx-text-fill: white;");

        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
        final File[] f = new File[1];

        chooseFileButton.setOnAction(e -> {
            f[0] = fileChooser.showOpenDialog(primaryStage);
            if (f[0] != null) {
                try (Scanner sc = new Scanner(f[0])) {
                    String number = sc.nextLine();
                    numOfCities = Integer.parseInt(number);
                    int numOfLine = 0;
                    city = new String[numOfCities];
                    String cityEnd = "";
                    input = "";

                    start.getItems().clear();
                    end.getItems().clear();

                    while (sc.hasNext()) {
                        numOfLine++;
                        if (numOfLine == 1) {
                            String s = sc.nextLine();
                            String[] str = s.split(", ");

                            cityEnd = str[1];
                            city[0] = str[0];
                            city[numOfCities - 1] = str[1];
                            continue;
                        }
                        String s = sc.nextLine();
                        input += s + "\n";
                        String[] str = s.split(", ");
                        city[numOfLine - 2] = str[0];
                        start.getItems().addAll(str[0]);
                        end.getItems().addAll(str[0]);
                    }

                    start.getItems().addAll(cityEnd);
                    end.getItems().addAll(cityEnd);

                    start.setValue(start.getItems().get(0));
                    end.setValue(end.getItems().get(numOfCities - 1));
                    buildFullGraph();

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        VBox loadControls = new VBox(25,
                startCity, start,
                endCity, end,
                chooseFileButton
        );
        loadControls.setPadding(new Insets(40));
        loadControls.setAlignment(Pos.TOP_CENTER);

        loadPane = new VBox(loadControls);
        loadPane.setStyle("-fx-background-color: #E0F2F1;");
        loadPane.setAlignment(Pos.TOP_CENTER);

        // --- Screen 2: Cost & Best Path ---
        TextField bestCostField = new TextField();
        bestCostField.setEditable(false);
        bestCostField.setPromptText("Minimum Cost");
        bestCostField.setFont(buttonFont);
        bestCostField.setPrefWidth(250);
        bestCostField.setPrefHeight(40);

        Button findMinCost = new Button("Calculate");
        findMinCost.setFont(buttonFont);
        findMinCost.setStyle("-fx-background-color: #0288D1; -fx-text-fill: white;");

        HBox costBox = new HBox(20, bestCostField, findMinCost);
        costBox.setAlignment(Pos.CENTER);
        costBox.setPadding(new Insets(20));

        TextField pathField = new TextField();
        pathField.setEditable(false);
        pathField.setPromptText("Best Path");
        pathField.setFont(buttonFont);
        pathField.setPrefWidth(520);
        pathField.setPrefHeight(40);

        Button printPath = new Button("Show Path");
        printPath.setFont(buttonFont);
        printPath.setStyle("-fx-background-color: #0288D1; -fx-text-fill: white;");

        HBox pathBox = new HBox(20, pathField, printPath);
        pathBox.setAlignment(Pos.CENTER);
        pathBox.setPadding(new Insets(20));

        costPane = new VBox(40, costBox, pathBox);
        costPane.setStyle("-fx-background-color: #E3F2FD;");
        costPane.setAlignment(Pos.CENTER);

        // --- Screen 3: Cost Table ---
        Label lbTable = new Label("Cost Table");
        lbTable.setFont(titleFont);
        lbTable.setTextFill(Color.DARKSLATEGRAY);

        TextArea taTable = new TextArea();
        taTable.setEditable(false);
        taTable.setFont(Font.font("Courier New", 15));
        taTable.setPrefSize(700, 380);

        Button showTable = new Button("Display Table");
        showTable.setFont(buttonFont);
        showTable.setStyle("-fx-background-color: #D84315; -fx-text-fill: white;");

        VBox tableBox = new VBox(20, lbTable, taTable, showTable);
        tableBox.setAlignment(Pos.CENTER);
        tableBox.setPadding(new Insets(40));

        tablePane = new VBox(tableBox);
        tablePane.setStyle("-fx-background-color: #FBE9E7;");
        tablePane.setAlignment(Pos.CENTER);

        // --- Screen 4: Alternative Paths ---
        Label altPathsLabel = new Label("Alternative Paths");
        altPathsLabel.setFont(titleFont);
        altPathsLabel.setTextFill(Color.DARKSLATEGRAY);

        TextArea othersArea = new TextArea();
        othersArea.setEditable(false);
        othersArea.setFont(buttonFont);
        othersArea.setPrefSize(700, 380);

        Button printOthers = new Button("Show Alternatives");
        printOthers.setFont(buttonFont);
        printOthers.setStyle("-fx-background-color: #6A1B9A; -fx-text-fill: white;");

        VBox altBox = new VBox(20, altPathsLabel, othersArea, printOthers);
        altBox.setAlignment(Pos.CENTER);
        altBox.setPadding(new Insets(40));

        altPathsPane = new VBox(altBox);
        altPathsPane.setStyle("-fx-background-color: #F3E5F5;");
        altPathsPane.setAlignment(Pos.CENTER);

        // --- Sidebar navigation ---
        btnLoadScreen.setOnAction(e -> switchScreen(loadPane));
        btnCostScreen.setOnAction(e -> switchScreen(costPane));
        btnTableScreen.setOnAction(e -> switchScreen(tablePane));
        btnAltScreen.setOnAction(e -> switchScreen(altPathsPane));

        VBox sidebar1 = new VBox(20, btnLoadScreen, btnCostScreen, btnTableScreen, btnAltScreen);
        sidebar1.setPadding(new Insets(30));
        sidebar1.setStyle("-fx-background-color: #263238;");
        sidebar1.setPrefWidth(200);

        // --- Main content area ---
        mainStack = new StackPane(loadPane, costPane, tablePane, altPathsPane);
        costPane.setVisible(false);
        tablePane.setVisible(false);
        altPathsPane.setVisible(false);

        // --- Root layout ---
        BorderPane root = new BorderPane();
        root.setLeft(sidebar1);
        root.setCenter(mainStack);

        // --- Button actions for your logic ---
        findMinCost.setOnAction(e -> {
            if (toCity >= fromCity) {
                Dynmic(start, end, input);
                bestCostField.setText(Integer.toString(table[0][numOfCities - 1]));
            } else {
                bestCostField.setText("Sorry, no direct way.");
            }
        });

        printPath.setOnAction(e -> {
            if (toCity >= fromCity && table[0][numOfCities - 1] != Integer.MAX_VALUE)
                pathField.setText(printPath(next, startingCity, next[0][numOfCities - 1]) + destination);
            else
                pathField.setText("Sorry, no direct way.");
        });

        printOthers.setOnAction(e -> {
            if (toCity >= fromCity && table[0][numOfCities - 1] != Integer.MAX_VALUE)
                othersArea.setText(printShortestPathsToDestination(table, city, startingCity, destination));
            else
                othersArea.setText("Sorry, no direct way.");
        });

        showTable.setOnAction(e -> {
            taTable.clear();
            StringBuilder sb = new StringBuilder();

            sb.append(String.format("%-12s", ""));
            for (int i = 0; i < numOfCities; i++) {
                sb.append(String.format("%-12s", city[i]));
            }
            sb.append("\n");

            for (int i = 0; i < numOfCities; i++) {
                sb.append(String.format("%-12s", city[i]));
                for (int j = 0; j < numOfCities; j++) {
                    if (table[i][j] == Integer.MAX_VALUE) sb.append(String.format("%-12s", ""));
                    else sb.append(String.format("%-12d", table[i][j]));
                }
                sb.append("\n");
            }

            taTable.setText(sb.toString());
        });

        // --- Show stage ---
        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setTitle("New Route Planner UI");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    private void switchScreen(Pane paneToShow) {
        loadPane.setVisible(false);
        costPane.setVisible(false);
        tablePane.setVisible(false);
        altPathsPane.setVisible(false);
        paneToShow.setVisible(true);
    }

    // ============= printPath method ====================

    public static String printPath(String[][] arr, String src, String cities) {
        int size = toCity;
        String path = "";
        int diff = 0;
        while (!cities.equals(src)) {
            for (int j = size; j >= fromCity; j--) {
                if (j == fromCity)
                    break;
                if (city[j + d].equals(cities)) {
                    diff = size - j;
                    path = city[j + d] + " -> " + path; // Start -> B -> E -> I
                    // -> J
                    cities = arr[0][toCity - diff]; // I
                }
            }
        }
        return src + " -> " + path;
    }

    // ======== printShortestPathsToDestination method =================

    public static String printShortestPathsToDestination(int[][] table, String[] city, String source,
                                                         String destination) {
        String result = "";
        int shortestDistance = table[0][numOfCities - 1];

        if (shortestDistance != Integer.MAX_VALUE) { // If there is a direct
            // connection from the
            // source to the
            // destination
            List<Path> shortestPaths = new ArrayList<>();
            List<String> currentPath = new ArrayList<>();
            currentPath.add(city[fromCity]);
            printAllShortestPathsHelper(table, city, fromCity, toCity, currentPath, shortestPaths);
            result += "Shortest paths from " + source + " to " + destination + ":\n";
            if (shortestPaths.isEmpty()) {
                result += "No paths found.\n";
            } else {
                int count = 0;
                for (int i = 1; i < shortestPaths.size(); i++) {
                    Path path = shortestPaths.get(i);
                    result += "Path: " + path.getPath() + "\n";
                    result += "Cost: " + path.getCost() + "\n";
                    count++;
                    if (count == 2) {
                        break;
                    }
                }
            }
            return result;
        }
        return "No direct connection from " + source + " to " + destination;
    }

    // ============== printAllShortestPathsHelper method
    // ============================

    private static void printAllShortestPathsHelper(int[][] table, String[] city, int currentIndex,
                                                    int destinationIndex, List<String> currentPath, List<Path> shortestPaths) {

        //            currentIndex
        if (currentIndex < 0 || currentIndex >= table.length) {
            return;
        }

        if (currentIndex == destinationIndex) {
            //
            shortestPaths.add(new Path(String.join(" -> ", currentPath), calculatePathCost(table, currentPath)));
        } else {
            for (int i = 0; i < city.length; i++) {
                //            i
                if (i < 0 || i >= table.length) {
                    continue;
                }

                if (table[currentIndex][i] != Integer.MAX_VALUE && i != currentIndex) {
                    currentPath.add(city[i]);
                    printAllShortestPathsHelper(table, city, i, destinationIndex, currentPath, shortestPaths);
                    currentPath.remove(currentPath.size() - 1);
                }
            }
        }
    }

    // ============ calculatePathCost method ==================

    private static int calculatePathCost(int[][] table, List<String> path) {
        int cost = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            int city1Index = getIndex(path.get(i));
            int city2Index = getIndex(path.get(i + 1));
            cost += table[city1Index][city2Index];
        }
        return cost;
    }

    // ============== getIndex method ====================

    private static int getIndex(String cityName) {

        for (int i = 0; i < city.length; i++) {
            if (city[i].equals(cityName)) {
                return i;
            }
        }
        return -1;
    }



    public void Dynmic(ComboBox<String> start, ComboBox<String> end, String input) {
        startingCity = start.getValue();
        destination = end.getValue();
        fromCity = start.getSelectionModel().getSelectedIndex();
        toCity = end.getSelectionModel().getSelectedIndex();
        d = fromCity;
        numOfCities = toCity - fromCity + 1;
        table = new int[numOfCities][numOfCities];
        next = new String[numOfCities][numOfCities];

        // ----------------------------------------------------
        /*
         * Initialize the distance table with 0 for same cities and MAX_VALUE
         * for different cities
         *
         * Initialize the next array with "X" to represent no direct path
         * initially.
         */
        for (int i = 0; i < numOfCities; i++) { // fill the table with initial
            // values
            for (int j = 0; j < numOfCities; j++) {
                if (i == j)
                    table[i][j] = 0;/// distance city of i to city of j this is
                /// the same and = 0
                else
                    table[i][j] = Integer.MAX_VALUE;
                next[i][j] = "X";/// this is array 2D , and contan on the next
                /// city
            }
        }

        // ----------------------------------------------------

        String[] line = new String[numOfCities - 1];
        line = input.split("\n");/// make the split for the input string

        for (int i = 0; i < numOfCities - 1; i++) {
            // take the city in the string and the cost for this city
            String[] parts = line[i + fromCity].split(", (?=\\[)");

            /// city1 0 --> numOfCities - 1
            int city1 = i;

            for (int j = 1; j < parts.length; j++) {/// delete this [] and make

                String[] cityAndCosts = parts[j].replaceAll("[\\[\\]]", "").split(",");

                String item = cityAndCosts[0].trim(); // item is the city
                int city2 = 0;

                for (int k = fromCity; k <= toCity; k++) {
                    if (start.getItems().get(k).equals(item)) {
                        city2 = k - fromCity;
                        break;
                    }
                }

                int petrolCost = Integer.parseInt(cityAndCosts[1].trim());
                int hotelCost = Integer.parseInt(cityAndCosts[2].trim());

                table[city1][city2] = petrolCost + hotelCost;

            }
        }

        // ----------------------------------------------------

        for (int i = 0; i < numOfCities; i++) {
            for (int j = 0; j < numOfCities; j++) {
                if (j < i)
                    table[i][j] = Integer.MAX_VALUE;
                if (i == j)
                    table[i][j] = 0;
            }
        }

        // ----------------------------------------------------

        /// this is here the relation
        System.out.println();
        for (int i = 0; i < numOfCities; i++) { // fill the table with minimum
            for (int j = 0; j < numOfCities; j++) {
                for (int k = 0; k < numOfCities; k++) {

                    if (table[j][i] == Integer.MAX_VALUE || table[i][k] == Integer.MAX_VALUE)
                        continue;

                    if (table[j][k] > table[j][i] + table[i][k]) {
                        table[j][k] = table[j][i] + table[i][k];
                        next[j][k] = city[i + d];

                    }
                }
            }
        }

        // ----------------------------------------------------

        for (int i = 1; i < numOfCities; i++) {
            if (next[0][i] == "X")
                next[0][i] = startingCity;
            else
                break;
        }

        // ----------------------------------------------------

        fromCity = fromCity - d; // fromCity = 0
        toCity = toCity - d;
        for (int i = 0; i < next.length; i++)
            if (table[0][i] == 0 || table[0][i] == Integer.MAX_VALUE)
                next[0][i] = "X";

    }


    private void buildFullGraph() {
        table = new int[numOfCities][numOfCities];
        next = new String[numOfCities][numOfCities];

        // Initialize table and next
        for (int i = 0; i < numOfCities; i++) {
            for (int j = 0; j < numOfCities; j++) {
                if (i == j) {
                    table[i][j] = 0;
                    next[i][j] = city[i];  // next hop to self is self
                } else {
                    table[i][j] = Integer.MAX_VALUE;
                    next[i][j] = null;     // no known path yet
                }
            }
        }

        // Parse input lines to fill direct edges
        String[] lines = input.split("\n");
        for (int i = 0; i < lines.length; i++) {
            String[] parts = lines[i].split(", (?=\\[)");
            int cityIndex = getIndex(parts[0].trim());
            if (cityIndex == -1) continue;

            for (int j = 1; j < parts.length; j++) {
                String[] values = parts[j].replaceAll("[\\[\\]]", "").split(",");
                if (values.length != 3) continue;

                String adjCity = values[0].trim();
                int petrolCost = Integer.parseInt(values[1].trim());
                int hotelCost = Integer.parseInt(values[2].trim());
                int adjIndex = getIndex(adjCity);
                if (adjIndex == -1) continue;

                table[cityIndex][adjIndex] = petrolCost + hotelCost;
                next[cityIndex][adjIndex] = city[adjIndex];  // next hop for direct edge is the adjacent city itself
            }
        }

        // Floyd-Warshall to compute shortest paths for all pairs and update next hop
        for (int k = 0; k < numOfCities; k++) {
            for (int i = 0; i < numOfCities; i++) {
                for (int j = 0; j < numOfCities; j++) {
                    if (table[i][k] == Integer.MAX_VALUE || table[k][j] == Integer.MAX_VALUE)
                        continue;

                    int newDist = table[i][k] + table[k][j];
                    if (table[i][j] > newDist) {
                        table[i][j] = newDist;
                        next[i][j] = next[i][k];  // update next hop along the new shorter path
                    }
                }
            }
        }
    }




    public static void main(String[] args) throws FileNotFoundException {
        launch(args);
    }
}

