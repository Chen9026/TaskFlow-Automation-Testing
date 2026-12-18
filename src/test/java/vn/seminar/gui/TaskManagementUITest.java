
package vn.seminar.gui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.assertj.swing.core.BasicRobot;
import org.assertj.swing.core.Robot;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.fixture.DialogFixture;
import org.assertj.swing.fixture.JOptionPaneFixture;
import org.assertj.swing.edt.GuiActionRunner;

import javax.swing.JDialog;
import javax.swing.JOptionPane;
import java.awt.Frame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TaskManagementUITest {

    private Robot robot;
    private FrameFixture window;

    @BeforeEach
    public void setUp() {

        robot = BasicRobot.robotWithNewAwtHierarchy();

        Frame frame = GuiActionRunner.execute(() -> {
            TaskManagementApp app = new TaskManagementApp();
            app.setVisible(true);
            return app;
        });

        window = new FrameFixture(robot, frame);
        window.show();
        robot.waitForIdle();
    }

    // TC01: Check Dashboard
    @Test
    public void testDashboardIsDisplayed() {

        window.label("lblPageTitle")
                .requireText("Dashboard");

        window.button("btnAdd").requireVisible();
        window.table("taskTable").requireVisible();

        assertEquals(6, window.table("taskTable").rowCount());

        System.out.println("PASS TC01: Dashboard displayed.");
    }

    // TC02: Add New Task
    @Test
    public void testAddNewTask() {

        window.button("btnAdd").click();
        robot.waitForIdle();

        JDialog dialog = robot.finder().findByName(
                "taskDialog", JDialog.class
        );

        DialogFixture taskDialog = new DialogFixture(robot, dialog);

        taskDialog.textBox("dialogTaskName")
                .setText("Automation Testing Task");

        taskDialog.comboBox("dialogPriority")
                .selectItem("High");

        taskDialog.comboBox("dialogStatus")
                .selectItem("To Do");

        taskDialog.button("btnDialogSave").click();
        robot.waitForIdle();

        assertEquals(7, window.table("taskTable").rowCount());

        boolean found = false;

        for (int i = 0; i < window.table("taskTable").rowCount(); i++) {
            String name = window.table("taskTable")
                    .target()
                    .getValueAt(i, 1)
                    .toString();

            if ("Automation Testing Task".equals(name)) {
                found = true;
                break;
            }
        }

        assertTrue(found, "New task should appear in the table.");

        System.out.println("PASS TC02: Add new task.");
    }

    // TC03: Search Existing Task
    @Test
    public void testSearchTask() {

        window.textBox("txtSearch").setText("Java assignment");

        window.button("btnSearch").click();
        robot.waitForIdle();

        int resultCount = window.table("taskTable").rowCount();

        assertEquals(1, resultCount,
                "Search should return exactly one matching task.");

        String result = window.table("taskTable")
                .target()
                .getValueAt(0, 1)
                .toString();

        assertTrue(result.contains("Java assignment"));

        System.out.println("PASS TC03: Search existing task.");
    }

    // TC04: Edit Task
    @Test
    public void testEditTask() {

        window.table("taskTable").selectRows(0);

        window.button("btnUpdate").click();
        robot.waitForIdle();

        JDialog dialog = robot.finder().findByName(
                "taskDialog", JDialog.class
        );

        DialogFixture taskDialog = new DialogFixture(robot, dialog);

        taskDialog.textBox("dialogTaskName")
                .setText("Updated Java Assignment");

        taskDialog.comboBox("dialogPriority")
                .selectItem("High");

        taskDialog.comboBox("dialogStatus")
                .selectItem("Completed");

        taskDialog.button("btnDialogSave").click();
        robot.waitForIdle();

        String updatedName = window.table("taskTable")
                .target()
                .getValueAt(0, 1)
                .toString();

        assertEquals("Updated Java Assignment", updatedName);

        System.out.println("PASS TC04: Edit task.");
    }

    // TC05: Delete Task
    @Test
    public void testDeleteTask() {

        int oldCount = window.table("taskTable").rowCount();

        window.table("taskTable").selectRows(0);

        window.button("btnDelete").click();
        robot.waitForIdle();

        JOptionPane optionPane = robot.finder().findByType(
                JOptionPane.class
        );

        JOptionPaneFixture confirmDialog =
                new JOptionPaneFixture(robot, optionPane);

        confirmDialog.yesButton().click();
        robot.waitForIdle();

        assertEquals(
                oldCount - 1,
                window.table("taskTable").rowCount(),
                "Task count should decrease by one after deletion."
        );

        System.out.println("PASS TC05: Delete task.");
    }

    // TC06: Search Non-existing Task
    @Test
    public void testSearchNonExistingTask() {

        window.textBox("txtSearch")
                .setText("TaskDoesNotExist123");

        window.button("btnSearch").click();
        robot.waitForIdle();

        assertEquals(
                0,
                window.table("taskTable").rowCount(),
                "Search should return no result for an unknown task."
        );

        System.out.println("PASS TC06: Search non-existing task.");
    }

    @AfterEach
    public void tearDown() {

        if (window != null) {
            window.cleanUp();
        }

        if (robot != null) {
            robot.cleanUp();
        }
    }
}
