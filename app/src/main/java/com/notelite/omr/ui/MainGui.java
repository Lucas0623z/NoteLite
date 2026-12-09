//------------------------------------------------------------------------------------------------//
//                                                                                                //
//                                         M a i n G u i                                          //
//                                                                                                //
//------------------------------------------------------------------------------------------------//
// <editor-fold defaultstate="collapsed" desc="hdr">
//
//  Copyright © Audiveris 2026. All rights reserved.
//  Copyright © NoteLite 2026. Modified by NoteLite contributors.
//
//  This program is free software: you can redistribute it and/or modify it under the terms of the
//  GNU Affero General Public License as published by the Free Software Foundation, either version
//  3 of the License, or (at your option) any later version.
//
//  This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
//  without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
//  See the GNU Affero General Public License for more details.
//
//  You should have received a copy of the GNU Affero General Public License along with this
//  program.  If not, see <http://www.gnu.org/licenses/>.
//------------------------------------------------------------------------------------------------//
// </editor-fold>
package com.notelite.omr.ui;

import com.notelite.omr.Main;
import com.notelite.omr.OMR;
import com.notelite.omr.WellKnowns;
import com.notelite.omr.classifier.ShapeClassifier;
import com.notelite.omr.constant.Constant;
import com.notelite.omr.constant.ConstantManager;
import com.notelite.omr.constant.ConstantSet;
import com.notelite.omr.log.LogPane;
import com.notelite.omr.log.LogUtil;
import com.notelite.omr.plugin.PluginsManager;
import com.notelite.omr.score.PartwiseBuilder;
import com.notelite.omr.sheet.Book;
import com.notelite.omr.sheet.SheetStub;
import com.notelite.omr.sheet.Versions;
import com.notelite.omr.sheet.ui.BookActions;
import com.notelite.omr.sheet.ui.SheetPainter;
import com.notelite.omr.sheet.ui.SheetView;
import com.notelite.omr.sheet.ui.StubsController;
import com.notelite.omr.step.ui.StepMenu;
import com.notelite.omr.step.ui.StepMonitoring;
import com.notelite.omr.text.OCR;
import com.notelite.omr.text.OcrUtil;
import com.notelite.omr.text.tesseract.Languages;
import com.notelite.omr.ui.action.ActionManager;
import com.notelite.omr.ui.action.Actions;
import com.notelite.omr.ui.selection.MouseMovement;
import com.notelite.omr.ui.selection.StubEvent;
import com.notelite.omr.ui.symbol.MusicFont;
import com.notelite.omr.ui.util.ModelessOptionPane;
import com.notelite.omr.ui.util.SeparableMenu;
import com.notelite.omr.ui.util.UIUtil;
import com.notelite.omr.util.OmrExecutors;
import com.notelite.omr.util.WeakPropertyChangeListener;

import org.jdesktop.application.Application;
import org.jdesktop.application.ResourceMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.bushe.swing.event.EventSubscriber;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EventObject;
import java.util.List;
import java.util.concurrent.Callable;

import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;

/**
 * Class <code>MainGui</code> is the Java User Interface, the main class for displaying a
 * sheet, the message log and the various tools.
 * <p>
 * This user interface is structured according to BSAF life-cycle.
 *
 * @author Hervé Bitteur
 * @author NoteLite Contributors
 */
public class MainGui
        extends OmrGui
        implements EventSubscriber<StubEvent>, PropertyChangeListener
{
    //~ Static fields/initializers -----------------------------------------------------------------

    private static final Constants constants = new Constants();

    private static final Logger logger = LoggerFactory.getLogger(MainGui.class);

    //~ Instance fields ----------------------------------------------------------------------------

    /** Sheet tabbed pane, which may contain several views. */
    public StubsController stubsController;

    /** Official name of the application. */
    private String appName;

    /** The related concrete frame. */
    private JFrame frame;

    /** Log pane, which displays logging info. */
    private LogPane logPane;

    /** GlassPane needed to handle drag and drop from shape palette. */
    private final OmrGlassPane glassPane = new OmrGlassPane();

    /** Main pane with Sheet on top and Log on bottom. */
    private JSplitPane mainPane;

    /** Step menu. */
    private StepMenu stepMenu;

    /** Map of class resources. */
    private ResourceMap resources;

    /** Status widgets remain in the window when macOS owns the screen menu bar. */
    private JPanel macGauges;

    //~ Constructors -------------------------------------------------------------------------------

    /**
     * Creates a new <code>MainGui</code> instance, to handle any user display and interaction.
     */
    public MainGui ()
    {
    }

    //~ Methods ------------------------------------------------------------------------------------

    //----------//
    // clearLog //
    //----------//
    @Override
    public void clearLog ()
    {
        logPane.clearLog();
    }

    //--------------//
    // defineLayout //
    //--------------//
    private void defineLayout ()
    {
        // +=============================================================+
        // | menuBar               | voices |   progressBar     | memory |
        // +=============================================================+
        // | toolBar                                                     |
        // +=============================================================+
        // | +=========================================================+ |
        // | | stubsPane                                               | |
        // | | +=====================================================+ | |
        // | | | viewsPane                                           | | |
        // | | | +===================================+=============+ | | |
        // | | | | scrollView                        | boardsPane  | | | |
        // | | | |                                   |             | | | |
        // | | | |                                   |             | | | |
        // | | | |                                   |             | | | |
        // | | | |                                   |             | | | |
        // | | | |                                   |             | | | |
        // |m| | |                                   |             | | | |
        // |a| | |                                   |             | | | |
        // |i| | +===================================+=============+ | | |
        // |n| +=====================================================+ | |
        // |P+=========================================================+ |
        // |a| logPane                                                 | |
        // |n|                                                         | |
        // |e|                                                         | |
        // | +=========================================================+ |
        // +=============================================================+
        //

        // Global layout: toolbar on top, stubsPane at center, log at bottom
        final Container content = frame.getContentPane();
        content.setLayout(new BorderLayout());

        // Top: ToolBar
        if (macGauges != null) {
            JPanel top = new JPanel(new BorderLayout());
            top.add(ActionManager.getInstance().getToolBar(), BorderLayout.NORTH);
            top.add(macGauges, BorderLayout.SOUTH);
            content.add(top, BorderLayout.NORTH);
        } else {
            content.add(ActionManager.getInstance().getToolBar(), BorderLayout.NORTH);
        }

        // Center: stubsPane on top and Log on bottom
        mainPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, stubsController.getComponent(), null);
        mainPane.setBorder(null);
        mainPane.setContinuousLayout(true);
        mainPane.setOneTouchExpandable(true);
        mainPane.setResizeWeight(0.9d); // Give bulk space to upper part
        mainPane.setMinimumSize(new Dimension(500, 500)); // To make sure it is always visible
        mainPane.setDividerSize(8);

        // DIAGNOSTIC: forcing JTabbedPane opaque + WHITE on top of FlatMacLightLaf
        // caused an EDT paint-loop hang ("overlapping layers", no clickable area).
        // Disabled pending a non-painter-coupled fix.
        // java.awt.Component top = stubsController.getComponent();
        // if (top instanceof javax.swing.JComponent jc) {
        //     jc.setOpaque(true);
        //     jc.setBackground(java.awt.Color.WHITE);
        // }
        // mainPane.setBackground(new Color(0xD0, 0xD0, 0xD0));

        content.add(mainPane, BorderLayout.CENTER);
        mainPane.addPropertyChangeListener(JSplitPane.DIVIDER_LOCATION_PROPERTY, this);

        // Bottom: Log
        logPane = new LogPane();
        mainPane.setBottomComponent(logPane.getComponent());
    }

    //-------------//
    // defineMenus //
    //-------------//
    private void defineMenus ()
    {
        // Specific file menu
        JMenu fileMenu = new SeparableMenu();

        // Specific step menu
        stepMenu = new StepMenu(new SeparableMenu());

        // Specific plugin menu
        JMenu pluginMenu = PluginsManager.getInstance().getMenu(null);

        // For some specific top-level menus
        ActionManager mgr = ActionManager.getInstance();
        mgr.injectMenu(Actions.Domain.FILE.name(), fileMenu);
        mgr.injectMenu(Actions.Domain.STEP.name(), stepMenu.getMenu());
        mgr.injectMenu(Actions.Domain.PLUGIN.name(), pluginMenu);

        // All other commands (which may populate the toolBar as well)
        mgr.loadAllDescriptors();
        mgr.registerAllActions();

        // Specific history sub-menus in fileMenu
        for (int i = 0, itemCount = fileMenu.getItemCount(); i < itemCount; i++) {
            final JMenuItem item = fileMenu.getItem(i);

            if (item != null) {
                final String itemName = item.getName();

                if (itemName != null) {
                    BookActions ba = BookActions.getInstance();

                    if (itemName.equals("inputHistory")) {
                        ba.getImageHistoryMenu().populate((JMenu) item, BookActions.class);
                    }
                }
            }
        }

        // Specific history sub-menus in bookMenu
        JMenu bookMenu = mgr.getMenu(Actions.Domain.BOOK.name());
        mgr.injectMenu(Actions.Domain.BOOK.name(), bookMenu);

        for (int i = 0, itemCount = bookMenu.getItemCount(); i < itemCount; i++) {
            final JMenuItem item = bookMenu.getItem(i);

            if (item != null) {
                final String itemName = item.getName();

                if (itemName != null) {
                    BookActions ba = BookActions.getInstance();

                    if (itemName.equals("bookHistory")) {
                        ba.getBookHistoryMenu().populate((JMenu) item, BookActions.class);
                    }
                }
            }
        }

        // Menu bar
        JMenuBar innerBar = mgr.getMenuBar();

        // Gauges = voices | progress | memory
        JPanel gauges = new JPanel();
        gauges.setLayout(new BorderLayout());
        gauges.add(SheetPainter.getVoicePanel(), BorderLayout.WEST);
        gauges.add(StepMonitoring.createMonitor().getComponent(), BorderLayout.CENTER);
        gauges.add(new MemoryMeter().getComponent(), BorderLayout.EAST);

        // Outer bar = menu | gauges
        JMenuBar outerBar = new JMenuBar();
        outerBar.setLayout(new GridLayout(1, 0));
        outerBar.add(innerBar);
        outerBar.add(gauges);

        // Remove useless borders
        UIUtil.suppressBorders(gauges);
        innerBar.setBorder(null);
        outerBar.setBorder(null);

        if (WellKnowns.MAC_OS_X) {
            // Screen menus require JMenu children directly on the installed bar.
            // A nested bar and gauges cannot be exported to the macOS menu bar.
            MacApplication.adaptMenuShortcuts(innerBar);
            frame.setJMenuBar(innerBar);
            macGauges = gauges;
        } else {
            frame.setJMenuBar(outerBar);
        }
    }

    //---------------------//
    // displayConfirmation //
    //---------------------//
    @Override
    public boolean displayConfirmation (Object message)
    {
        return displayConfirmation(message, "Confirm");
    }

    //---------------------//
    // displayConfirmation //
    //---------------------//
    @Override
    public boolean displayConfirmation (Object message,
                                        String title)
    {
        return displayConfirmation(
                message,
                title,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
    }

    //---------------------//
    // displayConfirmation //
    //---------------------//
    @Override
    public boolean displayConfirmation (Object message,
                                        String title,
                                        int optionType,
                                        int messageType)
    {
        int answer = JOptionPane.showConfirmDialog(frame, message, title, optionType, messageType);

        return answer == JOptionPane.YES_OPTION;
    }

    //--------------//
    // displayError //
    //--------------//
    @Override
    public void displayError (Object message)
    {
        JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    //--------------------//
    // displayHtmlMessage //
    //--------------------//
    @Override
    public void displayHtmlMessage (String htmlStr)
    {
        JEditorPane htmlPane = new JEditorPane("text/html", htmlStr);
        htmlPane.setEditable(false);
        JOptionPane.showMessageDialog(frame, htmlPane, appName, JOptionPane.INFORMATION_MESSAGE);
    }

    //----------------//
    // displayMessage //
    //----------------//
    @Override
    public void displayMessage (Object message,
                                String title)
    {
        JOptionPane.showMessageDialog(frame, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    //------------------------//
    // displayModelessConfirm //
    //------------------------//
    @Override
    public int displayModelessConfirm (Object message)
    {
        return ModelessOptionPane.showModelessConfirmDialog(
                frame,
                message,
                "Confirm",
                JOptionPane.YES_NO_OPTION);
    }

    //----------------//
    // displayWarning //
    //----------------//
    @Override
    public void displayWarning (Object message)
    {
        displayWarning(message, "Warning");
    }

    //----------------//
    // displayWarning //
    //----------------//
    @Override
    public void displayWarning (Object message,
                                String title)
    {
        JOptionPane.showMessageDialog(frame, message, title, JOptionPane.WARNING_MESSAGE);
    }

    //----------//
    // getFrame //
    //----------//
    @Override
    public JFrame getFrame ()
    {
        return frame;
    }

    //--------------//
    // getGlassPane //
    //--------------//
    @Override
    public OmrGlassPane getGlassPane ()
    {
        return glassPane;
    }

    //---------//
    // getName //
    //---------//
    /**
     * Report an Observer name, as an EventSubscriber.
     *
     * @return observer name
     */
    public String getName ()
    {
        return "MainGui";
    }

    //------------//
    // initialize //
    //------------//
    @Override
    protected void initialize (String[] args)
    {
        logger.debug("MainGui. 1/initialize");

        // Launch background pre-loading tasks?
        if (constants.preloadCostlyPackages.isSet()) {
            ShapeClassifier.preload();
            PartwiseBuilder.preload();
        }
    }

    //-----------//
    // notifyLog //
    //-----------//
    @Override
    public void notifyLog ()
    {
        if (logPane != null) {
            logPane.notifyLog();
        }
    }

    //---------//
    // onEvent //
    //---------//
    /**
     * Notification of sheet selection, to update frame title.
     *
     * @param stubEvent the event about selected sheet
     */
    @Override
    public void onEvent (StubEvent stubEvent)
    {
        try {
            // Ignore RELEASING
            if (stubEvent.movement == MouseMovement.RELEASING) {
                return;
            }

            final SheetStub stub = stubEvent.getData();
            SwingUtilities.invokeLater( () -> {
                final StringBuilder sb = new StringBuilder();

                if (stub != null) {
                    Book book = stub.getBook();
                    // Frame title tells score name
                    sb.append(book.getRadix());
                }

                // Update frame title
                sb.append(" - ");

                sb.append(resources.getString("Application.title"));
                frame.setTitle(sb.toString());
            });
        } catch (Exception ex) {
            logger.warn(getClass().getName() + " onEvent error", ex);
        }
    }

    //----------------//
    // propertyChange //
    //----------------//
    /**
     * Notified on property change (such as local mainPane divider).
     *
     * @param evt the event details
     */
    @Override
    public void propertyChange (PropertyChangeEvent evt)
    {
        String propertyName = evt.getPropertyName();

        if (propertyName.equals(JSplitPane.DIVIDER_LOCATION_PROPERTY)) {
            SheetStub stub = stubsController.getSelectedStub();

            if ((stub != null) && stub.hasSheet()) {
                SheetView view = stub.getAssembly().getCurrentView();

                if (view != null) {
                    if (view.getBoardsPane() != null) {
                        // Force resizing of boards when log windows is resized.
                        view.getBoardsPane().resize();
                    }
                }
            }
        }
    }

    //-------//
    // ready //
    //-------//
    @Override
    protected void ready ()
    {
        logger.debug("MainGui. 3/ready");

        // Get resources, now that application is available
        resources = Application.getInstance().getContext().getResourceMap(getClass());

        // Adjust default texts
        UIUtil.adjustDefaultTexts();

        // Set application exit listener
        addExitListener(new GuiExitListener());

        if (WellKnowns.MAC_OS_X) {
            MacApplication.setupMacMenus();
            MacApplication.setupMacDockIcon();
        }

        // Weakly listen to OmrGui Actions parameters
        PropertyChangeListener weak = new WeakPropertyChangeListener(this);
        GuiActions.getInstance().addPropertyChangeListener(weak);

        // Check MusicFont is loaded
        MusicFont.checkMusicFont();

        // Just in case we already have messages pending
        notifyLog();

        // Perhaps time to check for a new release?
        Versions.considerPolling();

        // Check OCR languages
        Languages.getInstance().checkSupport();

        // Launch inputs, books & scripts
        for (Callable<Void> task : Main.getCli().getCliTasks()) {
            logger.info("MainGui submitting {}", task);
            OmrExecutors.getCachedLowExecutor().submit(task);
        }
    }

    //---------//
    // startup //
    //---------//
    @Override
    protected void startup ()
    {
        logger.debug("MainGui. 2/startup");
        logger.debug("{} version {}", WellKnowns.TOOL_NAME, WellKnowns.TOOL_REF);
        logger.info("\n{}", LogUtil.allInitialMessages());

        if (!OcrUtil.getOcr().isAvailable()) {
            logger.warn("{} Check log file for more details.", OCR.NO_OCR);
        }

        // Make the OmrGui instance available for the other classes
        OMR.gui = this;

        frame = getMainFrame();
        frame.setName("NoteLiteMainFrame"); // For SAF life cycle

        stubsController = StubsController.getInstance();
        stubsController.subscribe(this);

        defineMenus();
        defineLayout();

        // Allow dropping of files
        frame.setTransferHandler(new FileDropHandler());

        // Handle ghost drop from shape palette
        frame.setGlassPane(glassPane);

        // Use the defined application name
        appName = getContext().getResourceMap().getString("Application.name");

        // Here we go...
        show(frame);
    }

    //~ Inner Classes ------------------------------------------------------------------------------

    //-----------//
    // Constants //
    //-----------//
    private static class Constants
            extends ConstantSet
    {
        private final Constant.Boolean preloadCostlyPackages = new Constant.Boolean(
                true,
                "Should we preload costly packages in the background?");
    }

    //-----------------//
    // GuiExitListener //
    //-----------------//
    /**
     * Listener called when application asks for exit and does exit.
     */
    private static class GuiExitListener
            implements ExitListener
    {
        GuiExitListener ()
        {
        }

        @Override
        public boolean canExit (EventObject eo)
        {
            for (Book book : OMR.engine.getAllBooks()) {
                // Check whether the book has been saved (or user has declined)
                if (!BookActions.checkStored(book)) {
                    return false;
                }
            }

            return true;
        }

        @Override
        public void willExit (EventObject eo)
        {
            // Close all books
            int count = 0;

            final SheetStub currentStub = StubsController.getCurrentStub();
            final Book currentBook = (currentStub != null) ? currentStub.getBook() : null;

            // NB: Use a COPY of instances, to avoid concurrent modification
            final List<Book> allBooks = new ArrayList<>(OMR.engine.getAllBooks());
            Collections.reverse(allBooks);

            if (currentBook != null) {
                allBooks.remove(currentBook);
            }

            for (Book book : allBooks) {
                book.close(null);
                count++;
            }

            if (currentBook != null) {
                currentBook.close(currentStub.getNumber());
                count++;
            }

            logger.debug("{} book(s) closed", count);

            // Store latest constant values on disk
            ConstantManager.getInstance().storeResource();
        }
    }
}
