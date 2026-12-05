package mcmotd;

import javafx.animation.AnimationTimer;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.prefs.Preferences;

/** 4 月 1 日的物理彩蛋：元素掉下来、可拖、会碰撞，但仍能正常点击输入。 */
final class April {
    private static final String[] SELECTORS = {
        ".brand-title", ".brand-sub", ".search-field", ".edition-combo", ".filled-button",
        ".field-label", ".proxy-field", ".form-card", ".footer", ".chip", ".empty-title",
        ".empty-sub", ".empty-card", ".state-title", ".state-card", ".error-title",
        ".error-detail", ".hint", ".result", ".section-title", ".fact-label", ".fact-value",
        ".tag", ".sub", ".motd-flow", ".raw-title", ".copy-button"
    };
    private static final String KEY = "april";

    private April() {}

    static boolean wanted(Preferences prefs) {
        String force = System.getProperty("mcmotd.april", "");
        if ("false".equals(force)) return false;
        if ("true".equals(force)) return true;
        LocalDate now = LocalDate.now();
        if (now.getMonthValue() != 4 || now.getDayOfMonth() != 1) return false;
        int year = now.getYear();
        if (String.valueOf(year).equals(prefs.get(KEY, ""))) return false;
        prefs.put(KEY, String.valueOf(year));
        return true;
    }

    static void install(Parent root) {
        if (!"true".equals(System.getProperty("mcmotd.april.shot", ""))) {
            javafx.application.Platform.runLater(() -> run(root));
        } else {
            run(root, 90);
        }
    }

    private static void run(Parent root) {
        run(root, 0);
    }

    private static void run(Parent root, int preSteps) {
        List<Body> bodies = new ArrayList<>();
        Random rnd = new Random();
        for (String sel : SELECTORS) {
            if (bodies.size() >= 26) break;
            for (Node n : root.lookupAll(sel)) {
                if (bodies.size() >= 26) break;
                if (!n.isVisible() || bodies.stream().anyMatch(b -> b.node == n)) continue;
                javafx.geometry.Bounds b = n.getLayoutBounds();
                if (b.getWidth() < 8 || b.getHeight() < 8) continue;
                Body body = new Body(n);
                body.vx = (rnd.nextDouble() - 0.5) * 120;
                body.vy = -rnd.nextDouble() * 60;
                body.vr = (rnd.nextDouble() - 0.5) * 40;
                bodies.add(body);
                wireDrag(body);
            }
        }
        if (bodies.isEmpty()) return;

        if (preSteps > 0) {
            for (int i = 0; i < preSteps; i++) step(bodies, root, 1.0 / 60);
            return;
        }

        AnimationTimer timer = new AnimationTimer() {
            private long last = 0;
            @Override public void handle(long now) {
                if (last == 0) { last = now; return; }
                double dt = Math.min(0.04, (now - last) / 1e9);
                last = now;
                step(bodies, root, dt);
            }
        };
        timer.start();
    }

    private static void step(List<Body> bodies, Parent root, double dt) {
        double vw = root.getLayoutBounds().getWidth();
        double vh = root.getLayoutBounds().getHeight();
        for (Body b : bodies) {
            if (b.dragging) continue;
            if (b.asleep) continue;
            b.vy += 1100 * dt;
            b.y += b.vy * dt;
            b.x += b.vx * dt;
            if (b.x < 0) { b.x = 0; b.vx = Math.abs(b.vx) * 0.55; }
            if (b.x + b.w > vw) { b.x = vw - b.w; b.vx = -Math.abs(b.vx) * 0.55; }
            if (b.y + b.h > vh) {
                b.y = vh - b.h;
                if (b.vy > 0) b.vy = -b.vy * 0.38;
                b.vx *= 0.94;
                if (Math.abs(b.vy) < 30) b.vy = 0;
            }
            if (b.y < 0) { b.y = 0; if (b.vy < 0) b.vy = -b.vy * 0.3; }
            b.rot += b.vr * dt;
            b.vr *= 0.99;
            if (b.y + b.h > vh - 1 && Math.abs(b.vy) < 30 && Math.abs(b.vx) < 2) b.asleep = true;
            if (b.y + b.h > vh - 1 && Math.abs(b.vy) < 30) {
                b.vr *= 0.9;
                b.rot += (0 - b.rot) * 0.12;
            }
        }
        for (int i = 0; i < bodies.size(); i++) {
            for (int j = i + 1; j < bodies.size(); j++) collide(bodies.get(i), bodies.get(j));
        }
        for (Body b : bodies) b.apply();
    }

    private static void collide(Body a, Body b) {
        if (a.dragging || b.dragging) return;
        if (a.x + a.w < b.x || b.x + b.w < a.x) return;
        double ox = Math.min(a.x + a.w, b.x + b.w) - Math.max(a.x, b.x);
        double oy = Math.min(a.y + a.h, b.y + b.h) - Math.max(a.y, b.y);
        if (ox <= 0 || oy <= 0) return;
        a.asleep = false; b.asleep = false;
        if (ox < oy) {
            double dir = (a.x + a.w / 2 < b.x + b.w / 2) ? -1 : 1;
            a.x += dir * ox / 2; b.x -= dir * ox / 2;
            double tv = a.vx; a.vx = b.vx * 0.5; b.vx = tv * 0.5;
        } else {
            double dir = (a.y + a.h / 2 < b.y + b.h / 2) ? -1 : 1;
            a.y += dir * oy / 2; b.y -= dir * oy / 2;
            double tv = a.vy; a.vy = b.vy * 0.35; b.vy = tv * 0.35;
        }
    }

    private static void wireDrag(Body b) {
        Node n = b.node;
        final double[] start = new double[2];
        final double[] off = new double[2];
        final boolean[] moved = {false};
        final double[] last = new double[3];
        n.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            start[0] = e.getSceneX(); start[1] = e.getSceneY();
            off[0] = e.getSceneX() - b.x; off[1] = e.getSceneY() - b.y;
            moved[0] = false;
            last[0] = e.getSceneX(); last[1] = e.getSceneY(); last[2] = System.nanoTime();
        });
        n.addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            if (!moved[0]) {
                if (Math.hypot(e.getSceneX() - start[0], e.getSceneY() - start[1]) < 5) return;
                moved[0] = true;
                b.dragging = true;
                n.setViewOrder(-1);
            }
            double now = System.nanoTime();
            double dt = Math.max(8e6, now - last[2]) / 1e9;
            b.vx = (e.getSceneX() - last[0]) / dt;
            b.vy = (e.getSceneY() - last[1]) / dt;
            last[0] = e.getSceneX(); last[1] = e.getSceneY(); last[2] = now;
            b.x = e.getSceneX() - off[0];
            b.y = e.getSceneY() - off[1];
            b.apply();
            e.consume();
        });
        n.addEventHandler(MouseEvent.MOUSE_RELEASED, e -> { b.dragging = false; });
    }

    private static final class Body {
        final Node node;
        double x, y, w, h, vx, vy, rot, vr;
        final double x0, y0, tx0, ty0;
        boolean dragging;
        boolean asleep;

        Body(Node node) {
            this.node = node;
            this.w = node.getLayoutBounds().getWidth();
            this.h = node.getLayoutBounds().getHeight();
            javafx.geometry.Bounds b = node.localToScene(node.getLayoutBounds());
            this.x = b.getMinX();
            this.y = b.getMinY();
            this.x0 = this.x;
            this.y0 = this.y;
            this.tx0 = node.getTranslateX();
            this.ty0 = node.getTranslateY();
        }

        void apply() {
            node.setTranslateX(tx0 + (x - x0));
            node.setTranslateY(ty0 + (y - y0));
            node.setRotate(rot);
        }
    }
}
