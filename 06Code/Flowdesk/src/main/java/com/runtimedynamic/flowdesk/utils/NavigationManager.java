package com.runtimedynamic.flowdesk.utils;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.view.FrmCategories;
import com.runtimedynamic.flowdesk.view.FrmCustomers;
import com.runtimedynamic.flowdesk.view.FrmFlowdesk;
import com.runtimedynamic.flowdesk.view.FrmGenerateReport;
import com.runtimedynamic.flowdesk.view.FrmLogin;
import com.runtimedynamic.flowdesk.view.FrmOrders;
import com.runtimedynamic.flowdesk.view.FrmPayments;
import com.runtimedynamic.flowdesk.view.FrmProducts;
import com.runtimedynamic.flowdesk.view.FrmQuoter;
import com.runtimedynamic.flowdesk.view.FrmReports;
import com.runtimedynamic.flowdesk.view.FrmUsers;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

/**
 * Centraliza la navegación estilo historial del navegador entre pantallas:
 * Atrás cierra la pantalla actual y vuelve a la anterior; Adelante vuelve a
 * la pantalla que se había dejado atrás.
 */
public final class NavigationManager {

    private record ScreenSpec(
            Class<? extends JFrame> frameClass,
            String title,
            BooleanSupplier permission,
            Supplier<JFrame> factory) {
    }

    private static final class ScreenEntry {
        private final Class<? extends JFrame> frameClass;
        private final Supplier<JFrame> factory;

        private ScreenEntry(Class<? extends JFrame> frameClass, Supplier<JFrame> factory) {
            this.frameClass = frameClass;
            this.factory = factory;
        }
    }

    private static final List<ScreenSpec> WORKFLOW_MODULES = List.of(
            new ScreenSpec(FrmCustomers.class, "Clientes", AuthController::canAccessCustomers, FrmCustomers::new),
            new ScreenSpec(FrmCategories.class, "Categorías", AuthController::canAccessCategories, FrmCategories::new),
            new ScreenSpec(FrmProducts.class, "Productos y Servicios", AuthController::canAccessProducts, FrmProducts::new),
            new ScreenSpec(FrmQuoter.class, "Cotizador Rápido", () -> true, FrmQuoter::new),
            new ScreenSpec(FrmOrders.class, "Órdenes de Trabajo", AuthController::canAccessOrders, FrmOrders::new),
            new ScreenSpec(FrmPayments.class, "Caja y Pagos", AuthController::canAccessCash, FrmPayments::new),
            new ScreenSpec(FrmReports.class, "Reportes y PDF",
                    () -> AuthController.canAccessReports() || AuthController.canAccessGenerateReports(),
                    FrmReports::new),
            new ScreenSpec(FrmGenerateReport.class, "Generador de Reportes",
                    () -> AuthController.canAccessReports() || AuthController.canAccessGenerateReports(),
                    FrmGenerateReport::new),
            new ScreenSpec(FrmUsers.class, "Gestión de Usuarios", AuthController::canManageUsers, FrmUsers::new)
    );

    private static final Deque<ScreenEntry> backStack = new ArrayDeque<>();
    private static final Deque<ScreenEntry> forwardStack = new ArrayDeque<>();
    private static ScreenEntry currentScreen;
    private static boolean suppressAutoRecord = false;

    private NavigationManager() {
    }

    /** Reinicia el historial de navegación (por ejemplo al cerrar sesión). */
    public static synchronized void reset() {
        backStack.clear();
        forwardStack.clear();
        currentScreen = null;
        suppressAutoRecord = false;
    }

    /** Registra la pantalla principal cuando se abre por primera vez. */
    public static synchronized void onMainScreenOpened() {
        if (currentScreen == null) {
            currentScreen = entryForClass(FrmFlowdesk.class);
        }
    }

    /**
     * Abre una pantalla como nueva navegación: guarda la pantalla actual en el
     * historial atrás, limpia el historial adelante y cierra/oculta la actual.
     */
    public static void openScreen(
            JFrame sourceFrame,
            Class<? extends JFrame> targetClass,
            Supplier<JFrame> factory) {
        if (sourceFrame == null || targetClass == null || factory == null) {
            return;
        }
        ScreenEntry target = new ScreenEntry(targetClass, factory);
        synchronized (NavigationManager.class) {
            ScreenEntry source = ensureCurrentEntry(sourceFrame);
            backStack.push(source);
            forwardStack.clear();
            currentScreen = target;
        }
        transition(sourceFrame, target);
    }

    /** Registra la apertura normal de un módulo fuera del flujo Atrás/Adelante. */
    public static synchronized void onModuleOpened(Class<? extends JFrame> moduleClass) {
        if (moduleClass == null || moduleClass == FrmFlowdesk.class || suppressAutoRecord) {
            return;
        }
        ScreenEntry current = currentScreen != null
                ? currentScreen
                : entryForClass(FrmFlowdesk.class);
        if (current.frameClass != moduleClass) {
            backStack.push(current);
        }
        forwardStack.clear();
        currentScreen = entryForClass(moduleClass);
    }

    /** Devuelve true si existe una pantalla anterior a la que volver. */
    public static synchronized boolean canGoBack(Class<? extends JFrame> currentClass) {
        if (currentClass == null || currentClass == FrmFlowdesk.class) {
            return false;
        }
        return true;
    }

    /** Devuelve true si existe una pantalla siguiente en el historial. */
    public static synchronized boolean canGoForward(Class<? extends JFrame> currentClass) {
        return !forwardStack.isEmpty();
    }

    /** Calcula la pantalla destino de Atrás sin modificar el historial. */
    public static synchronized Class<? extends JFrame> peekBackTarget(Class<? extends JFrame> currentClass) {
        if (!backStack.isEmpty()) {
            return backStack.peek().frameClass;
        }
        if (currentClass != null && currentClass != FrmFlowdesk.class) {
            return FrmFlowdesk.class;
        }
        return null;
    }

    /** Calcula la pantalla destino de Adelante sin modificar el historial. */
    public static synchronized Class<? extends JFrame> peekForwardTarget(Class<? extends JFrame> currentClass) {
        if (forwardStack.isEmpty()) {
            return null;
        }
        return forwardStack.peek().frameClass;
    }

    /** Obtiene la siguiente pantalla permitida para el usuario en el flujo de trabajo. */
    public static Class<? extends JFrame> nextWorkflowScreen(Class<? extends JFrame> currentClass) {
        int startIndex = 0;
        if (currentClass != null && currentClass != FrmFlowdesk.class) {
            startIndex = WORKFLOW_MODULES.size();
            for (int i = 0; i < WORKFLOW_MODULES.size(); i++) {
                if (WORKFLOW_MODULES.get(i).frameClass() == currentClass) {
                    startIndex = i + 1;
                    break;
                }
            }
        }
        for (int i = startIndex; i < WORKFLOW_MODULES.size(); i++) {
            ScreenSpec spec = WORKFLOW_MODULES.get(i);
            if (spec.permission().getAsBoolean()) {
                return spec.frameClass();
            }
        }
        return null;
    }

    /** Obtiene el nombre legible de una pantalla registrada. */
    public static String getScreenTitle(Class<? extends JFrame> frameClass) {
        if (frameClass == null || frameClass == FrmFlowdesk.class) {
            return "Panel Principal";
        }
        for (ScreenSpec spec : WORKFLOW_MODULES) {
            if (spec.frameClass() == frameClass) {
                return spec.title();
            }
        }
        return frameClass.getSimpleName();
    }

    public static String getBackTooltip(Class<? extends JFrame> currentClass) {
        Class<? extends JFrame> target = peekBackTarget(currentClass);
        if (target == null) {
            return "No hay pantalla anterior";
        }
        return "Atrás: volver a " + getScreenTitle(target) + " (Alt+←)";
    }

    public static String getForwardTooltip(Class<? extends JFrame> currentClass) {
        Class<? extends JFrame> target = peekForwardTarget(currentClass);
        if (target == null) {
            return "No hay pantalla siguiente en el historial";
        }
        return "Adelante: ir a " + getScreenTitle(target) + " (Alt+→)";
    }

    /**
     * Retrocede a la pantalla anterior: cierra la actual y abre la anterior.
     */
    public static void goBack(JFrame currentFrame) {
        if (currentFrame == null) {
            return;
        }
        ScreenEntry target;
        synchronized (NavigationManager.class) {
            if (!backStack.isEmpty()) {
                target = backStack.pop();
            } else if (!(currentFrame instanceof FrmFlowdesk)) {
                target = entryForClass(FrmFlowdesk.class);
            } else {
                return;
            }
            ScreenEntry current = ensureCurrentEntry(currentFrame);
            forwardStack.push(current);
            currentScreen = target;
        }
        transition(currentFrame, target);
    }

    /**
     * Avanza a la pantalla siguiente del historial: cierra la actual y abre la siguiente.
     */
    public static void goForward(JFrame currentFrame) {
        if (currentFrame == null) {
            return;
        }
        ScreenEntry target;
        synchronized (NavigationManager.class) {
            if (forwardStack.isEmpty()) {
                return;
            }
            target = forwardStack.pop();
            ScreenEntry current = ensureCurrentEntry(currentFrame);
            backStack.push(current);
            currentScreen = target;
        }
        transition(currentFrame, target);
    }

    /** Acción unificada para el botón Cerrar / Volver de los módulos. */
    public static void closeToPrevious(JFrame currentFrame) {
        if (currentFrame == null || currentFrame instanceof FrmFlowdesk) {
            return;
        }
        goBack(currentFrame);
    }

    /** Cierra la sesión actual desde cualquier pantalla y vuelve al inicio de sesión. */
    public static void logout(JFrame currentFrame) {
        reset();
        AuthController.logout();
        for (Frame frame : Frame.getFrames()) {
            if (frame instanceof FrmFlowdesk || frame == currentFrame) {
                frame.dispose();
            }
        }
        new FrmLogin().setVisible(true);
    }

    public static synchronized Class<? extends JFrame> consumeBackTarget(Class<? extends JFrame> currentClass) {
        ScreenEntry target;
        if (!backStack.isEmpty()) {
            target = backStack.pop();
        } else if (currentClass != null && currentClass != FrmFlowdesk.class) {
            target = entryForClass(FrmFlowdesk.class);
        } else {
            return null;
        }
        ScreenEntry current = ensureCurrentEntry(currentClass);
        forwardStack.push(current);
        currentScreen = target;
        return target.frameClass;
    }

    public static synchronized Class<? extends JFrame> consumeForwardTarget(Class<? extends JFrame> currentClass) {
        if (forwardStack.isEmpty()) {
            return null;
        }
        ScreenEntry target = forwardStack.pop();
        ScreenEntry current = ensureCurrentEntry(currentClass);
        backStack.push(current);
        currentScreen = target;
        return target.frameClass;
    }

    private static ScreenEntry ensureCurrentEntry(JFrame frame) {
        if (currentScreen != null && currentScreen.frameClass == frame.getClass()) {
            return currentScreen;
        }
        return ensureCurrentEntry(frame.getClass());
    }

    private static ScreenEntry ensureCurrentEntry(Class<? extends JFrame> frameClass) {
        if (currentScreen != null && currentScreen.frameClass == frameClass) {
            return currentScreen;
        }
        return entryForClass(frameClass);
    }

    private static ScreenEntry entryForClass(Class<? extends JFrame> frameClass) {
        if (frameClass == FrmFlowdesk.class) {
            return new ScreenEntry(FrmFlowdesk.class, FrmFlowdesk::new);
        }
        for (ScreenSpec spec : WORKFLOW_MODULES) {
            if (spec.frameClass() == frameClass) {
                return new ScreenEntry(frameClass, spec.factory());
            }
        }
        return new ScreenEntry(frameClass, null);
    }

    private static void transition(JFrame sourceFrame, ScreenEntry targetEntry) {
        JFrame targetFrame = null;
        if (targetEntry.frameClass == FrmFlowdesk.class) {
            targetFrame = findDisplayableFrame(FrmFlowdesk.class);
        }
        if (targetFrame == null) {
            if (targetEntry.factory == null) {
                return;
            }
            synchronized (NavigationManager.class) {
                suppressAutoRecord = true;
            }
            try {
                targetFrame = targetEntry.factory.get();
            } finally {
                synchronized (NavigationManager.class) {
                    suppressAutoRecord = false;
                }
            }
        }
        if (targetFrame == null) {
            return;
        }
        if (sourceFrame != null && sourceFrame != targetFrame) {
            if (sourceFrame instanceof FrmFlowdesk) {
                sourceFrame.setVisible(false);
            } else {
                sourceFrame.dispose();
            }
        }
        if ((targetFrame.getExtendedState() & Frame.ICONIFIED) != 0) {
            targetFrame.setState(targetFrame.getExtendedState() & ~Frame.ICONIFIED);
        }
        targetFrame.setVisible(true);
        targetFrame.toFront();
        targetFrame.requestFocus();
        if (targetFrame instanceof FrmFlowdesk desk) {
            desk.refreshNavigationState();
        }
    }

    private static JFrame findDisplayableFrame(Class<? extends JFrame> frameClass) {
        for (Frame frame : Frame.getFrames()) {
            if (frameClass.isInstance(frame) && frame.isDisplayable()) {
                return (JFrame) frame;
            }
        }
        return null;
    }

    /**
     * Integra el botón Atrás y Salir en el encabezado de cada módulo,
     * y unifica el botón Cerrar y Escape.
     */
    public static void attachModuleNavigation(
            JFrame frame,
            JPanel pnlHeader,
            JLabel lblTitle,
            JLabel lblProfileInfo,
            JButton btnClose) {
        if (frame == null) {
            return;
        }
        onModuleOpened(frame.getClass());

        JButton btnBack = createHeaderNavButton("Atrás", "back", false);
        btnBack.addActionListener(e -> goBack(frame));

        JButton btnForward = createHeaderNavButton("Adelante", "forward", false);
        btnForward.addActionListener(e -> goForward(frame));

        JButton btnExit = createHeaderNavButton("Salir", "logout", true);
        btnExit.setToolTipText("Salir del sistema (con confirmación)");
        btnExit.addActionListener(e -> UiHelper.confirmAndExit(frame));

        updateNavButtonState(btnBack, "back", canGoBack(frame.getClass()), getBackTooltip(frame.getClass()));
        updateNavButtonState(btnForward, "forward", canGoForward(frame.getClass()), getForwardTooltip(frame.getClass()));

        if (pnlHeader != null && lblTitle != null && lblProfileInfo != null) {
            pnlHeader.removeAll();
            pnlHeader.setLayout(new BorderLayout(16, 0));
            pnlHeader.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            pnlHeader.add(lblTitle, BorderLayout.WEST);

            JPanel pnlRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            pnlRight.setOpaque(false);
            lblProfileInfo.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
            pnlRight.add(lblProfileInfo);
            pnlRight.add(btnBack);
            pnlRight.add(btnForward);
            pnlRight.add(btnExit);

            pnlHeader.add(pnlRight, BorderLayout.EAST);
            pnlHeader.revalidate();
            pnlHeader.repaint();
        }

        if (btnClose != null) {
            for (ActionListener listener : btnClose.getActionListeners()) {
                btnClose.removeActionListener(listener);
            }
            btnClose.addActionListener(e -> closeToPrevious(frame));
            btnClose.setToolTipText("Cerrar y volver a " + getScreenTitle(peekBackTarget(frame.getClass())) + " (Esc)");
        }

        installHistoryShortcuts(frame);
        JRootPane root = frame.getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "flowdesk.close");
        root.getActionMap().put("flowdesk.close", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                closeToPrevious(frame);
            }
        });

        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeToPrevious(frame);
            }
        });
    }

    /** Crea un botón de navegación estilizado para barras oscuras de encabezado. */
    public static JButton createHeaderNavButton(String text, String iconKind, boolean danger) {
        JButton button = new JButton(text);
        UiHelper.styleTopNavButton(button, iconKind, false, danger);
        button.setHorizontalTextPosition(
                "forward".equals(iconKind) ? SwingConstants.LEFT : SwingConstants.RIGHT);
        return button;
    }

    /** Actualiza el estado visual, habilitación y tooltip de un botón de navegación. */
    public static void updateNavButtonState(JButton button, String iconKind, boolean enabled, String tooltip) {
        if (button == null) {
            return;
        }
        button.setEnabled(enabled);
        button.setToolTipText(tooltip);
        UiHelper.setTopNavSelected(button, iconKind, false);
    }

    /** Registra los atajos Alt+Izquierda (Atrás) y Alt+Derecha (Adelante) en la ventana. */
    public static void installHistoryShortcuts(JFrame frame) {
        if (frame == null) {
            return;
        }
        JRootPane root = frame.getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, InputEvent.ALT_DOWN_MASK), "flowdesk.nav.back");
        root.getActionMap().put("flowdesk.nav.back", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (canGoBack(frame.getClass())) {
                    goBack(frame);
                }
            }
        });

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, InputEvent.ALT_DOWN_MASK), "flowdesk.nav.forward");
        root.getActionMap().put("flowdesk.nav.forward", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (canGoForward(frame.getClass())) {
                    goForward(frame);
                }
            }
        });
    }
}
