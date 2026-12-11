package com.runtimedynamic.flowdesk.utils;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.view.FrmCategories;
import com.runtimedynamic.flowdesk.view.FrmCustomers;
import com.runtimedynamic.flowdesk.view.FrmFlowdesk;
import com.runtimedynamic.flowdesk.view.FrmGenerateReport;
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

/**
 * Centraliza la navegación consistente entre pantallas (Atrás/Volver,
 * Siguiente/Adelante, Cerrar y Salir con confirmación).
 */
public final class NavigationManager {

    private record ScreenSpec(
            Class<? extends JFrame> frameClass,
            String title,
            BooleanSupplier permission,
            Supplier<JFrame> factory) {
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

    private static final Deque<Class<? extends JFrame>> backStack = new ArrayDeque<>();
    private static final Deque<Class<? extends JFrame>> forwardStack = new ArrayDeque<>();
    private static Class<? extends JFrame> currentModule;
    private static boolean navigatingViaHistory = false;

    private NavigationManager() {
    }

    /** Reinicia el historial de navegación (por ejemplo al cerrar sesión). */
    public static synchronized void reset() {
        backStack.clear();
        forwardStack.clear();
        currentModule = null;
        navigatingViaHistory = false;
    }

    /** Registra la apertura normal de un módulo fuera del flujo Atrás/Adelante. */
    public static synchronized void onModuleOpened(Class<? extends JFrame> moduleClass) {
        if (moduleClass == null || moduleClass == FrmFlowdesk.class) {
            return;
        }
        if (!navigatingViaHistory) {
            if (currentModule != null && currentModule != moduleClass) {
                backStack.push(currentModule);
            }
            forwardStack.clear();
            currentModule = moduleClass;
        }
    }

    /** Devuelve true si existe una pantalla anterior a la que volver. */
    public static synchronized boolean canGoBack(Class<? extends JFrame> currentClass) {
        if (currentClass == FrmFlowdesk.class) {
            return !backStack.isEmpty();
        }
        return true;
    }

    /** Devuelve true si existe una pantalla siguiente en el historial o en el flujo de módulos. */
    public static synchronized boolean canGoForward(Class<? extends JFrame> currentClass) {
        return peekForwardTarget(currentClass) != null;
    }

    /** Calcula la pantalla destino de Atrás/Volver sin modificar el historial. */
    public static synchronized Class<? extends JFrame> peekBackTarget(Class<? extends JFrame> currentClass) {
        if (!backStack.isEmpty()) {
            return backStack.peek();
        }
        if (currentClass != FrmFlowdesk.class) {
            return FrmFlowdesk.class;
        }
        return null;
    }

    /** Calcula la pantalla destino de Siguiente/Adelante sin modificar el historial. */
    public static synchronized Class<? extends JFrame> peekForwardTarget(Class<? extends JFrame> currentClass) {
        if (!forwardStack.isEmpty()) {
            return forwardStack.peek();
        }
        return nextWorkflowScreen(currentClass);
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
            return "Ya se encuentra en la pantalla inicial";
        }
        return "Atrás: volver a " + getScreenTitle(target) + " (Alt+←)";
    }

    public static String getForwardTooltip(Class<? extends JFrame> currentClass) {
        Class<? extends JFrame> target = peekForwardTarget(currentClass);
        if (target == null) {
            return "No hay pantallas siguientes disponibles";
        }
        return "Adelante: ir a " + getScreenTitle(target) + " (Alt+→)";
    }

    /**
     * Retrocede a la pantalla anterior en el historial o vuelve al Panel Principal.
     */
    public static void goBack(JFrame currentFrame) {
        if (currentFrame == null) {
            return;
        }
        Class<? extends JFrame> target = consumeBackTarget(currentFrame.getClass());
        if (target == null) {
            return;
        }
        openTargetScreen(target);
        if (!(currentFrame instanceof FrmFlowdesk)) {
            currentFrame.dispose();
        }
    }

    /**
     * Avanza a la pantalla siguiente en el historial o al siguiente módulo permitido.
     */
    public static void goForward(JFrame currentFrame) {
        if (currentFrame == null) {
            return;
        }
        Class<? extends JFrame> target = consumeForwardTarget(currentFrame.getClass());
        if (target == null) {
            return;
        }
        openTargetScreen(target);
        if (!(currentFrame instanceof FrmFlowdesk)) {
            currentFrame.dispose();
        }
    }

    /** Acción unificada para el botón Cerrar / Volver de los módulos. */
    public static void closeToPrevious(JFrame currentFrame) {
        goBack(currentFrame);
    }

    public static synchronized Class<? extends JFrame> consumeBackTarget(Class<? extends JFrame> currentClass) {
        Class<? extends JFrame> target;
        if (!backStack.isEmpty()) {
            target = backStack.pop();
        } else if (currentClass != FrmFlowdesk.class) {
            target = FrmFlowdesk.class;
        } else {
            return null;
        }
        forwardStack.push(currentClass);
        currentModule = (target == FrmFlowdesk.class) ? null : target;
        return target;
    }

    public static synchronized Class<? extends JFrame> consumeForwardTarget(Class<? extends JFrame> currentClass) {
        Class<? extends JFrame> target = !forwardStack.isEmpty()
                ? forwardStack.pop()
                : nextWorkflowScreen(currentClass);
        if (target == null) {
            return null;
        }
        if (currentClass != FrmFlowdesk.class) {
            backStack.push(currentClass);
        }
        currentModule = (target == FrmFlowdesk.class) ? null : target;
        return target;
    }

    private static void openTargetScreen(Class<? extends JFrame> targetClass) {
        for (Frame frame : Frame.getFrames()) {
            if (targetClass.isInstance(frame) && frame.isDisplayable()) {
                frame.setState(Frame.NORMAL);
                frame.setVisible(true);
                frame.toFront();
                frame.requestFocus();
                if (targetClass != FrmFlowdesk.class) {
                    return;
                }
                return;
            }
        }
        if (targetClass == FrmFlowdesk.class) {
            new FrmFlowdesk().setVisible(true);
            return;
        }

        for (ScreenSpec spec : WORKFLOW_MODULES) {
            if (spec.frameClass() == targetClass) {
                synchronized (NavigationManager.class) {
                    navigatingViaHistory = true;
                }
                try {
                    JFrame next = spec.factory().get();
                    next.setVisible(true);
                } finally {
                    synchronized (NavigationManager.class) {
                        navigatingViaHistory = false;
                    }
                }
                return;
            }
        }
    }

    /**
     * Integra botones consistentes de Atrás/Volver, Siguiente/Adelante y Salir en el encabezado
     * de cada pantalla de módulo, y unifica el botón Cerrar y Escape.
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

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                synchronized (NavigationManager.class) {
                    if (!navigatingViaHistory && currentModule == frame.getClass()) {
                        currentModule = null;
                    }
                }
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
