package app.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import app.math.dim2.Mat2;
import app.math.dim2.Vec2;
import app.math.dim3.Mat3;
import app.math.dim3.Vec3;

import java.util.function.Consumer;

public final class MatrixPanel extends BorderPane {

    // ----------- Controls -----------
    public final CheckBox showStandardBasisGrid = new CheckBox("Standard basis grid");
    public final CheckBox showAfterA   = new CheckBox("After A");
    public final CheckBox showAfterBA  = new CheckBox("After BA");
    public final CheckBox showVectors  = new CheckBox("Basis vectors");
    public final CheckBox showDetA  = new CheckBox("Det area (A)");
    public final CheckBox showDetB  = new CheckBox("Det area (B)");
    public final CheckBox showDetBA = new CheckBox("Det area (B·A)");

    public final CheckBox showVector = new CheckBox("Show vector v");
    public final CheckBox showAv     = new CheckBox("Show A·v");
    public final CheckBox showBv     = new CheckBox("Show B·v");
    public final CheckBox showBAv    = new CheckBox("Show B·A·v");

    public final Slider animSlider = new Slider(0, 2, 0);
    public final Button playBtn = new Button("Play");
    public final Button resetBtn = new Button("Reset view");
    public final Button resetAllBtn = new Button("Reset all");

    private final ChoiceBox<String> modeChoice = new ChoiceBox<>();
    private final ToggleGroup dimGroup = new ToggleGroup();
    private final RadioButton rb2d = new RadioButton("2D");
    private final RadioButton rb3d = new RadioButton("3D");

    // -------- rectangular size state --------
    // 2D sizes
    private int aRows2D = 2, aCols2D = 2; // A: rows/cols
    private int bRows2D = 2, bCols2D = 2; // B: rows/cols  (constraint: aRows2D == bCols2D)

    // 3D sizes
    private int aRows3D = 3, aCols3D = 3;
    private int bRows3D = 3, bCols3D = 3; // constraint: aRows3D == bCols3D

    // vector size state
    private int vRows2D = 2; // 1..2
    private int vRows3D = 3; // 1..3

    // -------- matrices 2D --------
    private final TextField a11 = tf("1"), a12 = tf("0"), a21 = tf("0"), a22 = tf("1");
    private final TextField b11 = tf("1"), b12 = tf("0"), b21 = tf("0"), b22 = tf("1");

    // vector 2D
    private final TextField v2x = tf("1"), v2y = tf("1");

    // -------- matrices 3D --------
    private final TextField a311 = tf("1"), a312 = tf("0"), a313 = tf("0");
    private final TextField a321 = tf("0"), a322 = tf("1"), a323 = tf("0");
    private final TextField a331 = tf("0"), a332 = tf("0"), a333 = tf("1");

    private final TextField b311 = tf("1"), b312 = tf("0"), b313 = tf("0");
    private final TextField b321 = tf("0"), b322 = tf("1"), b323 = tf("0");
    private final TextField b331 = tf("0"), b332 = tf("0"), b333 = tf("1");

    // vector 3D
    private final TextField v3x = tf("1"), v3y = tf("1"), v3z = tf("1");


    // -------- matrix arrays (for size logic) --------
    private final TextField[][] A2F = {{a11,a12},{a21,a22}};
    private final TextField[][] B2F = {{b11,b12},{b21,b22}};
    private final TextField[][] A3F = {
            {a311,a312,a313},
            {a321,a322,a323},
            {a331,a332,a333}
    };
    private final TextField[][] B3F = {
            {b311,b312,b313},
            {b321,b322,b323},
            {b331,b332,b333}
    };

    // vector fields arrays
    private final TextField[] V2F = { v2x, v2y };
    private final TextField[] V3F = { v3x, v3y, v3z };

    // -------- arrows: rows on right, cols on bottom --------
    private final Button a2RowsInc = arrowBtn("▲");
    private final Button a2RowsDec = arrowBtn("▼");
    private final Button a2ColsDec = arrowBtn("◀");
    private final Button a2ColsInc = arrowBtn("▶");

    private final Button b2RowsInc = arrowBtn("▲");
    private final Button b2RowsDec = arrowBtn("▼");
    private final Button b2ColsDec = arrowBtn("◀");
    private final Button b2ColsInc = arrowBtn("▶");

    private final Button a3RowsInc = arrowBtn("▲");
    private final Button a3RowsDec = arrowBtn("▼");
    private final Button a3ColsDec = arrowBtn("◀");
    private final Button a3ColsInc = arrowBtn("▶");

    private final Button b3RowsInc = arrowBtn("▲");
    private final Button b3RowsDec = arrowBtn("▼");
    private final Button b3ColsDec = arrowBtn("◀");
    private final Button b3ColsInc = arrowBtn("▶");

    // vector resize buttons
    private final Button v2RowsInc = arrowBtn("▲");
    private final Button v2RowsDec = arrowBtn("▼");

    private final Button v3RowsInc = arrowBtn("▲");
    private final Button v3RowsDec = arrowBtn("▼");

    // swapped content (instead of tabs)
    private final StackPane dimContent = new StackPane();
    private final Pane pane2d = build2DPane();
    private final Pane pane3d = build3DPane();

    private Consumer<Void> onChanged = v -> {};

    public MatrixPanel() {
        setPadding(new Insets(12));

        // --- dimension toggle ---
        rb2d.setToggleGroup(dimGroup);
        rb3d.setToggleGroup(dimGroup);
        rb2d.setSelected(true);

        var dimRow = new HBox(10, rb2d, rb3d);
        dimRow.setAlignment(Pos.CENTER_LEFT);

        // --- mode ---
        modeChoice.getItems().addAll("Static A", "Static BA", "Animate A -> B");
        modeChoice.getSelectionModel().select(0);

        var modeRow = new HBox(10, new Label("Mode:"), modeChoice);
        modeRow.setAlignment(Pos.CENTER_LEFT);

        // --- dimension content ---
        dimContent.getChildren().setAll(pane2d);

        // --- animation slider style ---
        animSlider.setShowTickLabels(true);
        animSlider.setShowTickMarks(true);
        animSlider.setMajorTickUnit(1);
        animSlider.setMinorTickCount(4);
        animSlider.setBlockIncrement(0.05);

        var animRow = new HBox(10, new Label("t:"), animSlider, playBtn);
        animRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(animSlider, Priority.ALWAYS);

        var btnRow = new HBox(10, resetBtn, resetAllBtn);
        btnRow.setAlignment(Pos.CENTER_LEFT);

        // --- view toggles ---
        var viewBox = new VBox(8,
                new Label("View"),
                showStandardBasisGrid, showAfterA, showAfterBA, showVectors, showDetA, showDetB, showDetBA
        );
        viewBox.setPadding(new Insets(10));
        viewBox.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 10;");

        // --- vector toggles ---
        var vecBox = new VBox(8,
                new Label("Vectors"),
                showVector, showAv, showBv, showBAv
        );
        vecBox.setPadding(new Insets(10));
        vecBox.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 10;");

        var top = new VBox(10, dimRow, modeRow, dimContent, viewBox, vecBox, animRow, btnRow);
        top.setFillWidth(true);
        setCenter(top);

        wireSizeButtons();
        attachListeners();
        applyDefaults(); // also applies visibility and fires once
    }

    // ------------------------------------------------------------
    // Build panes
    // ------------------------------------------------------------
    private Pane build2DPane() {
        var gridA = new GridPane();
        gridA.setHgap(6); gridA.setVgap(6);
        gridA.add(a11, 0, 0); gridA.add(a12, 1, 0);
        gridA.add(a21, 0, 1); gridA.add(a22, 1, 1);

        var gridB = new GridPane();
        gridB.setHgap(6); gridB.setVgap(6);
        gridB.add(b11, 0, 0); gridB.add(b12, 1, 0);
        gridB.add(b21, 0, 1); gridB.add(b22, 1, 1);

        var aBox = matrixBox("A", gridA, a2RowsInc, a2RowsDec, a2ColsDec, a2ColsInc);
        var bBox = matrixBox("B", gridB, b2RowsInc, b2RowsDec, b2ColsDec, b2ColsInc);

        var vRow = new HBox(6, v2x, v2y);
        var vArrows = new VBox(6, v2RowsInc, v2RowsDec);
        vArrows.setAlignment(Pos.CENTER);

        var vbox = new VBox(6, new Label("v"), new HBox(8, vRow, vArrows));
        vbox.setPadding(new Insets(8,0,0,0));

        var root = new VBox(10, aBox, bBox, vbox);
        root.setPadding(new Insets(10));
        return root;
    }

    private Pane build3DPane() {
        var gridA = new GridPane();
        gridA.setHgap(6); gridA.setVgap(6);
        add3x3(gridA, a311,a312,a313, a321,a322,a323, a331,a332,a333);

        var gridB = new GridPane();
        gridB.setHgap(6); gridB.setVgap(6);
        add3x3(gridB, b311,b312,b313, b321,b322,b323, b331,b332,b333);

        var aBox = matrixBox("A", gridA, a3RowsInc, a3RowsDec, a3ColsDec, a3ColsInc);
        var bBox = matrixBox("B", gridB, b3RowsInc, b3RowsDec, b3ColsDec, b3ColsInc);

        var vRow = new HBox(6, v3x, v3y, v3z);
        var vArrows = new VBox(6, v3RowsInc, v3RowsDec);
        vArrows.setAlignment(Pos.CENTER);

        var vbox = new VBox(6, new Label("v"), new HBox(8, vRow, vArrows));
        vbox.setPadding(new Insets(8,0,0,0));


        var root = new VBox(10, aBox, bBox, vbox);
        root.setPadding(new Insets(10));
        return root;
    }

    private static Pane matrixBox(String title, GridPane matrixGrid,
                                  Button incRows, Button decRows,
                                  Button decCols, Button incCols) {

        var label = new Label(title);

        var rightArrows = new VBox(6, incRows, decRows);
        rightArrows.setAlignment(Pos.CENTER);

        var bottomArrows = new HBox(6, decCols, incCols);
        bottomArrows.setAlignment(Pos.CENTER);

        var center = new HBox(8, matrixGrid, rightArrows);
        center.setAlignment(Pos.CENTER_LEFT);

        var wrap = new VBox(6, label, center, bottomArrows);
        wrap.setPadding(new Insets(4, 0, 4, 0));
        return wrap;
    }

    private static Button arrowBtn(String s) {
        var b = new Button(s);
        b.setFocusTraversable(false);
        b.setMinWidth(28);
        b.setPrefWidth(28);
        b.setMaxWidth(28);
        return b;
    }

    private static void add3x3(GridPane g,
                               TextField r1c1, TextField r1c2, TextField r1c3,
                               TextField r2c1, TextField r2c2, TextField r2c3,
                               TextField r3c1, TextField r3c2, TextField r3c3) {
        g.add(r1c1, 0, 0); g.add(r1c2, 1, 0); g.add(r1c3, 2, 0);
        g.add(r2c1, 0, 1); g.add(r2c2, 1, 1); g.add(r2c3, 2, 1);
        g.add(r3c1, 0, 2); g.add(r3c2, 1, 2); g.add(r3c3, 2, 2);
    }

    // ------------------------------------------------------------
    // Size buttons logic
    // ------------------------------------------------------------
    private void wireSizeButtons() {
        // 2D controls affect 2D shape (both A and B)
        // 2D: A rows <-> B cols
        a2RowsInc.setOnAction(e -> changeA2Rows(+1));
        a2RowsDec.setOnAction(e -> changeA2Rows(-1));
        b2ColsInc.setOnAction(e -> changeB2Cols(+1));
        b2ColsDec.setOnAction(e -> changeB2Cols(-1));

        // 2D: independent dims
        a2ColsInc.setOnAction(e -> changeA2Cols(+1));
        a2ColsDec.setOnAction(e -> changeA2Cols(-1));
        b2RowsInc.setOnAction(e -> changeB2Rows(+1));
        b2RowsDec.setOnAction(e -> changeB2Rows(-1));

        // 3D: A rows <-> B cols
        a3RowsInc.setOnAction(e -> changeA3Rows(+1));
        a3RowsDec.setOnAction(e -> changeA3Rows(-1));
        b3ColsInc.setOnAction(e -> changeB3Cols(+1));
        b3ColsDec.setOnAction(e -> changeB3Cols(-1));

        // 3D: independent dims
        a3ColsInc.setOnAction(e -> changeA3Cols(+1));
        a3ColsDec.setOnAction(e -> changeA3Cols(-1));
        b3RowsInc.setOnAction(e -> changeB3Rows(+1));
        b3RowsDec.setOnAction(e -> changeB3Rows(-1));

        // vector resize buttons
        v2RowsInc.setOnAction(e -> changeV2Rows(+1));
        v2RowsDec.setOnAction(e -> changeV2Rows(-1));

        v3RowsInc.setOnAction(e -> changeV3Rows(+1));
        v3RowsDec.setOnAction(e -> changeV3Rows(-1));


    }

    private void changeA2Rows(int delta) {
        int old = aRows2D;
        int neu = clampInt(old + delta, 1, 2);
        if (neu == old) return;

        aRows2D = neu;
        // rows(A) == cols(B)
        int oldBC = bCols2D;
        bCols2D = neu;

        if (aRows2D > old) initNewRow(A2F, 2, aRows2D, aCols2D);
        if (bCols2D > oldBC) initNewCol(B2F, 2, bRows2D, bCols2D);

        applyShape(A2F, 2, aRows2D, aCols2D);
        applyShape(B2F, 2, bRows2D, bCols2D);
        updateButtons();
        fire();
    }

    private void changeB2Cols(int delta) {
        int old = bCols2D;
        int neu = clampInt(old + delta, 1, 2);
        if (neu == old) return;

        bCols2D = neu;
        // cols(B) == rows(A)
        int oldAR = aRows2D;
        aRows2D = neu;

        if (bCols2D > old) initNewCol(B2F, 2, bRows2D, bCols2D);
        if (aRows2D > oldAR) initNewRow(A2F, 2, aRows2D, aCols2D);

        applyShape(A2F, 2, aRows2D, aCols2D);
        applyShape(B2F, 2, bRows2D, bCols2D);
        updateButtons();
        fire();
    }

    // independent
    private void changeA2Cols(int delta) {
        int old = aCols2D;
        int neu = clampInt(old + delta, 1, 2);
        if (neu == old) return;
        aCols2D = neu;

        if (aCols2D > old) initNewCol(A2F, 2, aRows2D, aCols2D);

        applyShape(A2F, 2, aRows2D, aCols2D);
        updateButtons();
        fire();
    }

    private void changeB2Rows(int delta) {
        int old = bRows2D;
        int neu = clampInt(old + delta, 1, 2);
        if (neu == old) return;
        bRows2D = neu;

        if (bRows2D > old) initNewRow(B2F, 2, bRows2D, bCols2D);

        applyShape(B2F, 2, bRows2D, bCols2D);
        updateButtons();
        fire();
    }

    private void changeA3Rows(int delta) {
        int oldAR = aRows3D;
        int neu = clampInt(oldAR + delta, 1, 3);
        if (neu == oldAR) return;

        aRows3D = neu;

        // связь: rows(A) == cols(B)
        int oldBC = bCols3D;
        bCols3D = neu;

        // если выросли — инициализируем новые видимые клетки
        if (aRows3D > oldAR) initNewRow(A3F, 3, aRows3D, aCols3D);
        if (bCols3D > oldBC) initNewCol(B3F, 3, bRows3D, bCols3D);

        applyShape(A3F, 3, aRows3D, aCols3D);
        applyShape(B3F, 3, bRows3D, bCols3D);
        updateButtons();
        fire();
    }

    private void changeB3Cols(int delta) {
        int oldBC = bCols3D;
        int neu = clampInt(oldBC + delta, 1, 3);
        if (neu == oldBC) return;

        bCols3D = neu;

        // связь: cols(B) == rows(A)
        int oldAR = aRows3D;
        aRows3D = neu;

        if (bCols3D > oldBC) initNewCol(B3F, 3, bRows3D, bCols3D);
        if (aRows3D > oldAR) initNewRow(A3F, 3, aRows3D, aCols3D);

        applyShape(A3F, 3, aRows3D, aCols3D);
        applyShape(B3F, 3, bRows3D, bCols3D);
        updateButtons();
        fire();
    }

    private void changeA3Cols(int delta) {
        int old = aCols3D;
        int neu = clampInt(old + delta, 1, 3);
        if (neu == old) return;

        aCols3D = neu;
        if (aCols3D > old) initNewCol(A3F, 3, aRows3D, aCols3D);

        applyShape(A3F, 3, aRows3D, aCols3D);
        updateButtons();
        fire();
    }

    private void changeB3Rows(int delta) {
        int old = bRows3D;
        int neu = clampInt(old + delta, 1, 3);
        if (neu == old) return;

        bRows3D = neu;
        if (bRows3D > old) initNewRow(B3F, 3, bRows3D, bCols3D);

        applyShape(B3F, 3, bRows3D, bCols3D);
        updateButtons();
        fire();
    }

    private void changeV2Rows(int delta) {
        int old = vRows2D;
        int neu = clampInt(old + delta, 1, 2);
        if (neu == old) return;
        vRows2D = neu;

        applyVectorShape(V2F, vRows2D);
        updateButtons();
        fire();
    }

    private void changeV3Rows(int delta) {
        int old = vRows3D;
        int neu = clampInt(old + delta, 1, 3);
        if (neu == old) return;
        vRows3D = neu;

        applyVectorShape(V3F, vRows3D);
        updateButtons();
        fire();
    }

    private static void applyVectorShape(TextField[] V, int rows) {
        for (int i = 0; i < V.length; i++) {
            boolean vis = i < rows;
            V[i].setVisible(vis);
            V[i].setManaged(vis);
            if (!vis) V[i].setText("0");
        }
    }



    // new row index r = rows-1
    private static void initNewRow(TextField[][] M, int max, int rows, int cols) {
        int r = rows - 1;
        if (r < 0 || r >= max) return;
        for (int j = 0; j < max; j++) {
            if (j < cols) {
                M[r][j].setText((j == r) ? "1" : "0");
            } else {
                M[r][j].setText("0");
            }
        }
    }

    // new col index c = cols-1
    private static void initNewCol(TextField[][] M, int max, int rows, int cols) {
        int c = cols - 1;
        if (c < 0 || c >= max) return;
        for (int i = 0; i < max; i++) {
            if (i < rows) {
                M[i][c].setText((i == c) ? "1" : "0");
            } else {
                M[i][c].setText("0");
            }
        }
    }

    private static void applyShape(TextField[][] M, int max, int rows, int cols) {
        for (int i = 0; i < max; i++) {
            for (int j = 0; j < max; j++) {
                boolean vis = (i < rows && j < cols);
                M[i][j].setVisible(vis);
                M[i][j].setManaged(vis);
                if (!vis) M[i][j].setText("0");
            }
        }
    }

    private void updateButtons() {
        boolean is2D = !is3D();

        int max = is2D ? 2 : 3;

        int aRows = is2D ? aRows2D : aRows3D;
        int aCols = is2D ? aCols2D : aCols3D;

        int bRows = is2D ? bRows2D : bRows3D;
        int bCols = is2D ? bCols2D : bCols3D;

        setButtonsEnabledFor2D(is2D);

        // --- A rows (связаны с B cols) ---
        boolean canIncAR = aRows < max;
        boolean canDecAR = aRows > 1;

        // --- A cols ---
        boolean canIncAC = aCols < max;
        boolean canDecAC = aCols > 1;

        // --- B rows ---
        boolean canIncBR = bRows < max;
        boolean canDecBR = bRows > 1;

        // --- B cols (связаны с A rows) ---
        boolean canIncBC = bCols < max;
        boolean canDecBC = bCols > 1;

        if (is2D) {
            setEnabled(a2RowsInc, canIncAR);
            setEnabled(a2RowsDec, canDecAR);
            setEnabled(a2ColsInc, canIncAC);
            setEnabled(a2ColsDec, canDecAC);

            setEnabled(b2RowsInc, canIncBR);
            setEnabled(b2RowsDec, canDecBR);
            setEnabled(b2ColsInc, canIncBC);
            setEnabled(b2ColsDec, canDecBC);
        } else {
            setEnabled(a3RowsInc, canIncAR);
            setEnabled(a3RowsDec, canDecAR);
            setEnabled(a3ColsInc, canIncAC);
            setEnabled(a3ColsDec, canDecAC);

            setEnabled(b3RowsInc, canIncBR);
            setEnabled(b3RowsDec, canDecBR);
            setEnabled(b3ColsInc, canIncBC);
            setEnabled(b3ColsDec, canDecBC);
        }
    }


    private void setButtonsEnabledFor2D(boolean enable2D) {
        Button[] b2 = {a2RowsInc,a2RowsDec,a2ColsInc,a2ColsDec, b2RowsInc,b2RowsDec,b2ColsInc,b2ColsDec};
        Button[] b3 = {a3RowsInc,a3RowsDec,a3ColsInc,a3ColsDec, b3RowsInc,b3RowsDec,b3ColsInc,b3ColsDec};
        for (Button b : b2) b.setDisable(!enable2D);
        for (Button b : b3) b.setDisable(enable2D);
    }

    private static void setEnabled(Button b, boolean enabled) {
        b.setDisable(!enabled);
    }

    private static int clampInt(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    // ------------------------------------------------------------
    // Listeners & external API
    // ------------------------------------------------------------
    private void attachListeners() {
        Runnable fire = this::fire;

        for (var t : new TextField[]{
                a11,a12,a21,a22, b11,b12,b21,b22,
                v2x,v2y,
                a311,a312,a313,a321,a322,a323,a331,a332,a333,
                b311,b312,b313,b321,b322,b323,b331,b332,b333,
                v3x,v3y,v3z
        }) {
            t.textProperty().addListener((obs,o,n)-> fire.run());
        }

        for (var c : new CheckBox[]{
                showStandardBasisGrid,showAfterA,showAfterBA,showVectors,showDetA,showDetB,showDetBA,
                showVector,showAv,showBv,showBAv
        }) {
            c.selectedProperty().addListener((obs,o,n)-> fire.run());
        }

        animSlider.valueProperty().addListener((obs,o,n)-> fire.run());
        modeChoice.getSelectionModel().selectedIndexProperty().addListener((obs,o,n)-> fire.run());

        dimGroup.selectedToggleProperty().addListener((obs, o, n) -> {
            if (n == rb2d) dimContent.getChildren().setAll(pane2d);
            if (n == rb3d) dimContent.getChildren().setAll(pane3d);
            updateButtons();
            fire.run();
        });
    }

    public void setOnChanged(Consumer<Void> c) {
        this.onChanged = (c == null) ? v -> {} : c;
    }

    private void fire() {
        onChanged.accept(null);
    }

    public boolean is3D() {
        return rb3d.isSelected();
    }

    public int getModeIndex() {
        return modeChoice.getSelectionModel().getSelectedIndex();
    }

    // Under hood: still 2x2 / 3x3. Hidden cells are forced to 0.
    public Mat2 getA() {
        return new Mat2(p(a11), p(a12), p(a21), p(a22));
    }

    public Mat2 getB() {
        return new Mat2(p(b11), p(b12), p(b21), p(b22));
    }

    public Mat3 getA3() {
        return new Mat3(
                p(a311), p(a312), p(a313),
                p(a321), p(a322), p(a323),
                p(a331), p(a332), p(a333)
        );
    }

    public Mat3 getB3() {
        return new Mat3(
                p(b311), p(b312), p(b313),
                p(b321), p(b322), p(b323),
                p(b331), p(b332), p(b333)
        );
    }

    public Vec2 getV2() {
        double x = p(v2x);
        double y = (vRows2D >= 2) ? p(v2y) : 0.0;
        return new Vec2(x, y);
    }

    public Vec3 getV3() {
        double x = p(v3x);
        double y = (vRows3D >= 2) ? p(v3y) : 0.0;
        double z = (vRows3D >= 3) ? p(v3z) : 0.0;
        return new Vec3(x, y, z);
    }


    // Optional setters (keep them because you use panel.setA / panel.setV2 in drag)
    public void setA(Mat2 A) {
        a11.setText(d(A.a11())); a12.setText(d(A.a12()));
        a21.setText(d(A.a21())); a22.setText(d(A.a22()));
    }

    public void setB(Mat2 B) {
        b11.setText(d(B.a11())); b12.setText(d(B.a12()));
        b21.setText(d(B.a21())); b22.setText(d(B.a22()));
    }

    public void setA3(Mat3 A) {
        a311.setText(d(A.a11())); a312.setText(d(A.a12())); a313.setText(d(A.a13()));
        a321.setText(d(A.a21())); a322.setText(d(A.a22())); a323.setText(d(A.a23()));
        a331.setText(d(A.a31())); a332.setText(d(A.a32())); a333.setText(d(A.a33()));
    }

    public void setB3(Mat3 B) {
        b311.setText(d(B.a11())); b312.setText(d(B.a12())); b313.setText(d(B.a13()));
        b321.setText(d(B.a21())); b322.setText(d(B.a22())); b323.setText(d(B.a23()));
        b331.setText(d(B.a31())); b332.setText(d(B.a32())); b333.setText(d(B.a33()));
    }

    public void setV2(Vec2 v) {
        v2x.setText(d(v.x()));
        v2y.setText(d(v.y()));
    }

    public void setV3(Vec3 v) {
        v3x.setText(d(v.x()));
        v3y.setText(d(v.y()));
        v3z.setText(d(v.z()));
    }

    public void applyDefaults() {
        rb2d.setSelected(true);
        dimContent.getChildren().setAll(pane2d);

        setA(Mat2.I());
        setB(Mat2.I());
        setA3(Mat3.I());
        setB3(Mat3.I());

        setV2(new Vec2(1, 1));
        setV3(new Vec3(1, 1, 1));

        showStandardBasisGrid.setSelected(true);
        showAfterA.setSelected(true);
        showAfterBA.setSelected(true);
        showVectors.setSelected(true);

        showVector.setSelected(true);
        showAv.setSelected(true);
        showBv.setSelected(false);
        showBAv.setSelected(true);


        showDetA.setSelected(true);
        showDetB.setSelected(false);
        showDetBA.setSelected(false);


        modeChoice.getSelectionModel().select(0);
        animSlider.setValue(0);

        aRows2D = 2; aCols2D = 2;
        bRows2D = 2; bCols2D = aRows2D;

        aRows3D = 3; aCols3D = 3;
        bRows3D = 3; bCols3D = aRows3D;

        vRows2D = 2;
        vRows3D = 3;


        applyShape(A2F, 2, aRows2D, aCols2D);
        applyShape(B2F, 2, bRows2D, bCols2D);
        applyShape(A3F, 3, aRows3D, aCols3D);
        applyShape(B3F, 3, bRows3D, bCols3D);
        applyVectorShape(V2F, vRows2D);
        applyVectorShape(V3F, vRows3D);

        updateButtons();
        fire();
    }

    // ------------------------------------------------------------
    // Text helpers
    // ------------------------------------------------------------
    private static TextField tf(String s) {
        var t = new TextField(s);
        t.setPrefColumnCount(5);
        return t;
    }

    private static double p(TextField t) {
        try { return Double.parseDouble(t.getText().trim()); }
        catch (Exception e) { return 0.0; }
    }

    private static String d(double v) {
        if (Math.abs(v) < 1e-10) v = 0;
        String s = String.format("%.4f", v);
        s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        return s.isEmpty() ? "0" : s;
    }
}
