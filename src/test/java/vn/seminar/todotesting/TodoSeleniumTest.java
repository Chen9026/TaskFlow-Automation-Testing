
package vn.seminar.todotesting;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TodoSeleniumTest {

    private static WebDriver driver;
    private static WebDriverWait wait;

    private static int passed = 0;
    private static int failed = 0;

    private static final int PAUSE = 1000;

    // ==============================
    // 1. BROWSER SETUP AND CLEANUP
    // ==============================

    @BeforeAll
    public static void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();

        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        String url = Path.of("index.html")
                .toAbsolutePath()
                .toUri()
                .toString();

        driver.get(url);

        wait.until(d -> d.findElement(By.id("task-input")));

        System.out.println("================================");
        System.out.println("WEB APPLICATION TESTING");
        System.out.println("SELENIUM WEBDRIVER");
        System.out.println("================================");
    }

    @AfterAll
    public static void tearDown() {
        System.out.println("\n================================");
        System.out.println("TEST EXECUTION SUMMARY");
        System.out.println("PASSED: " + passed);
        System.out.println("FAILED: " + failed);
        System.out.println("TOTAL: " + (passed + failed));
        System.out.println("================================");

        if (driver != null) {
            driver.quit();
        }
    }

    // ==============================
    // 2. COMMON TEST METHODS
    // ==============================

    private static void pause() {
        try {
            Thread.sleep(PAUSE);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    private static List<WebElement> getTasks() {
        return driver.findElements(By.cssSelector("#task-list li"));
    }

    private static String getTaskName(int index) {
        return getTasks().get(index)
                .findElement(By.tagName("span"))
                .getText();
    }

    private static int findTaskIndex(String taskName) {
        List<WebElement> tasks = getTasks();

        for (int i = 0; i < tasks.size(); i++) {
            String name = tasks.get(i)
                    .findElement(By.tagName("span"))
                    .getText();

            if (name.equals(taskName)) {
                return i;
            }
        }

        return -1;
    }

    private static WebElement findTask(String taskName) {
        int index = findTaskIndex(taskName);

        if (index < 0) {
            throw new AssertionError("Task not found: " + taskName);
        }

        return getTasks().get(index);
    }

    private static String getCounter() {
        return driver.findElement(By.id("counter")).getText();
    }

    private static String getErrorMessage() {
        return driver.findElement(By.id("error-msg")).getText();
    }

    private static String getSuccessMessage() {
        return driver.findElement(By.id("success-msg")).getText();
    }

    private static void scrollToTask(WebElement task) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'instant',block:'nearest'});",
                task
        );
    }

    private static void addTask(String taskName) {
        WebElement input = driver.findElement(By.id("task-input"));

        input.clear();
        input.sendKeys(taskName);
        pause();

        driver.findElement(By.id("add-btn")).click();
        pause();

        int index = findTaskIndex(taskName);

        if (index >= 0) {
            scrollToTask(findTask(taskName));
        }
    }

    private static void completeTask(String taskName) {
        WebElement task = findTask(taskName);

        scrollToTask(task);

        WebElement checkbox = task.findElement(
                By.cssSelector("input[type='checkbox']")
        );

        checkbox.click();
        pause();
    }

    private static void deleteTask(String taskName) {
        WebElement task = findTask(taskName);

        scrollToTask(task);

        task.findElement(By.tagName("button")).click();
        pause();
    }

    private static void runTest(String name, Executable action)
            throws Throwable {

        System.out.println("\nRUNNING: " + name);

        try {
            action.execute();
            passed++;
            System.out.println("PASSED: " + name);

        } catch (Throwable e) {
            failed++;
            System.out.println("FAILED: " + name);
            System.out.println("REASON: " + e.getMessage());
            throw e;

        } finally {
            pause();
        }
    }

    private static DynamicTest createTest(
            String name,
            Executable action) {

        return DynamicTest.dynamicTest(
                name,
                () -> runTest(name, action)
        );
    }

    // ==============================
    // 3. TEST CASES
    // ==============================

    @TestFactory
    public Stream<DynamicTest> seleniumTests() {

        return Stream.of(

            // GROUP 1: ADD TASK

            createTest("TC01 - Add a new task", () -> {
                String task = "Prepare weekly lesson plan";

                addTask(task);

                assertTrue(findTaskIndex(task) >= 0);
            }),

            createTest("TC02 - Add Mandarin vocabulary task", () -> {
                String task = "Review Mandarin vocabulary";
                int before = getTasks().size();

                addTask(task);

                assertEquals(before + 1, getTasks().size());
                assertTrue(findTaskIndex(task) >= 0);
            }),

            createTest("TC03 - Add English worksheet task", () -> {
                String task = "Prepare English worksheet";

                addTask(task);

                assertTrue(findTaskIndex(task) >= 0);
            }),

            createTest("TC04 - Remove extra spaces from task name", () -> {
                String task = "Organize study materials";

                addTask("   " + task + "   ");

                assertTrue(findTaskIndex(task) >= 0);
            }),

            createTest("TC05 - Handle special characters", () -> {
                String task = "Prepare A&B lesson plan";

                addTask(task);

                assertTrue(findTaskIndex(task) >= 0);
            }),

            createTest("TC06 - Add task containing numbers", () -> {
                String task = "Practice 30 Mandarin sentences";

                addTask(task);

                assertTrue(findTaskIndex(task) >= 0);
            }),

            createTest("TC07 - Add a long task name", () -> {
                String task = "Prepare a complete presentation for the software testing seminar";

                addTask(task);

                assertTrue(findTaskIndex(task) >= 0);
            }),

            // GROUP 2: INPUT VALIDATION

            createTest("TC08 - Reject whitespace-only task", () -> {
                int before = getTasks().size();

                addTask("     ");

                assertEquals(before, getTasks().size());
            }),

            createTest("TC09 - Reject empty task", () -> {
                int before = getTasks().size();

                addTask("");

                assertEquals(before, getTasks().size());
            }),

            createTest("TC10 - Display empty task error message", () -> {
                driver.findElement(By.id("task-input")).clear();
                driver.findElement(By.id("add-btn")).click();
                pause();

                assertEquals(
                        "Please enter a task name!",
                        getErrorMessage()
                );
            }),

            createTest("TC11 - Clear error after valid input", () -> {
                String task = "Update course schedule";

                addTask(task);

                assertEquals("", getErrorMessage());
                assertTrue(findTaskIndex(task) >= 0);
            }),

            createTest("TC12 - Clear input after adding task", () -> {
                String task = "Prepare student feedback";

                addTask(task);

                assertEquals(
                        "",
                        driver.findElement(By.id("task-input"))
                                .getAttribute("value")
                );
            }),

            createTest("TC13 - Add task using Enter key", () -> {
                String task = "Write podcast episode outline";
                int before = getTasks().size();

                WebElement input = driver.findElement(By.id("task-input"));
                input.sendKeys(task);
                input.sendKeys(Keys.ENTER);
                pause();

                assertEquals(before + 1, getTasks().size());
                assertTrue(findTaskIndex(task) >= 0);
            }),

            createTest("TC14 - Reject whitespace using Enter key", () -> {
                int before = getTasks().size();

                WebElement input = driver.findElement(By.id("task-input"));
                input.clear();
                input.sendKeys("   ");
                input.sendKeys(Keys.ENTER);
                pause();

                assertEquals(before, getTasks().size());
            }),

            // GROUP 3: TASK STATUS AND CHECKBOX

            createTest("TC15 - Mark task as completed", () -> {
                String task = "Complete lesson plan for Monday";

                addTask(task);
                completeTask(task);

                WebElement item = findTask(task);

                assertTrue(item.findElement(
                        By.cssSelector("input[type='checkbox']")
                ).isSelected());

                assertTrue(item.findElement(By.tagName("span"))
                        .getAttribute("class").contains("done"));
            }),

            createTest("TC16 - Move completed task to bottom", () -> {
                String firstTask = "Organize classroom resources";
                String secondTask = "Prepare next lesson slides";

                addTask(firstTask);
                addTask(secondTask);

                completeTask(firstTask);

                assertEquals(
                        firstTask,
                        getTaskName(getTasks().size() - 1)
                );
            }),

            createTest("TC17 - Uncheck a completed task", () -> {
                String task = "Review completed assignments";

                addTask(task);
                completeTask(task);
                completeTask(task);

                WebElement item = findTask(task);

                WebElement checkbox = item.findElement(
                        By.cssSelector("input[type='checkbox']")
                );

                String cssClass = item.findElement(By.tagName("span"))
                        .getAttribute("class");

                assertFalse(checkbox.isSelected());
                assertFalse(cssClass != null && cssClass.contains("done"));
            }),

            createTest("TC18 - Keep counter unchanged after completion", () -> {
                String task = "Practice Java programming";

                addTask(task);
                int expectedCount = getTasks().size();

                completeTask(task);

                assertEquals(
                        "Tasks: " + expectedCount,
                        getCounter()
                );
            }),

            // GROUP 4: DELETE TASK

            createTest("TC19 - Delete a task", () -> {
                String task = "Remove outdated study notes";

                addTask(task);
                int before = getTasks().size();

                deleteTask(task);

                assertEquals(before - 1, getTasks().size());
                assertEquals(-1, findTaskIndex(task));
            }),

            createTest("TC20 - Display delete confirmation", () -> {
                String task = "Delete temporary meeting reminder";

                addTask(task);
                deleteTask(task);

                assertEquals(
                        "Task deleted successfully!",
                        getSuccessMessage()
                );
            }),

            createTest("TC21 - Delete a completed task", () -> {
                String task = "Archive finished course materials";

                addTask(task);
                completeTask(task);
                deleteTask(task);

                assertEquals(-1, findTaskIndex(task));
            }),

            createTest("TC22 - Delete selected task only", () -> {
                String taskToDelete = "Organize digital files";
                String remainingTask = "Prepare presentation slides";

                addTask(taskToDelete);
                addTask(remainingTask);

                int before = getTasks().size();

                deleteTask(taskToDelete);

                assertEquals(before - 1, getTasks().size());
                assertEquals(-1, findTaskIndex(taskToDelete));
                assertTrue(findTaskIndex(remainingTask) >= 0);
            }),

            // GROUP 5: TASK COUNTER

            createTest("TC23 - Verify task counter", () -> {
                assertEquals(
                        "Tasks: " + getTasks().size(),
                        getCounter()
                );
            }),

            createTest("TC24 - Increase counter after adding task", () -> {
                int before = getTasks().size();

                addTask("Plan monthly content calendar");

                assertEquals(
                        "Tasks: " + (before + 1),
                        getCounter()
                );
            }),

            createTest("TC25 - Decrease counter after deleting task", () -> {
                String task = "Remove duplicate content draft";

                addTask(task);
                int before = getTasks().size();

                deleteTask(task);

                assertEquals(
                        "Tasks: " + (before - 1),
                        getCounter()
                );
            }),

            createTest("TC26 - Count completed tasks", () -> {
                String task = "Finish software testing report";

                int before = getTasks().size();

                addTask(task);
                completeTask(task);

                assertEquals(
                        "Tasks: " + (before + 1),
                        getCounter()
                );

                assertEquals(before + 1, getTasks().size());
            }),

            // GROUP 6: COMBINED FUNCTIONAL TESTS

            createTest("TC27 - Add task when another task is completed", () -> {
                String completedTask = "Finish previous study assignment";
                String newTask = "Prepare tomorrow study schedule";

                addTask(completedTask);
                completeTask(completedTask);

                addTask(newTask);

                assertTrue(findTaskIndex(completedTask) >= 0);
                assertTrue(findTaskIndex(newTask) >= 0);

                assertFalse(findTask(newTask).findElement(
                        By.cssSelector("input[type='checkbox']")
                ).isSelected());
            }),

            createTest("TC28 - Add task after deleting another task", () -> {
                String temporaryTask = "Temporary shopping reminder";
                String newTask = "Prepare weekly expense report";

                addTask(temporaryTask);
                deleteTask(temporaryTask);

                int before = getTasks().size();

                addTask(newTask);

                assertEquals(before + 1, getTasks().size());
                assertTrue(findTaskIndex(newTask) >= 0);
            }),

            createTest("TC29 - Preserve existing tasks", () -> {
                String existingTask = "Prepare weekly lesson plan";
                String newTask = "Review monthly learning progress";

                assertTrue(findTaskIndex(existingTask) >= 0);

                addTask(newTask);

                assertTrue(findTaskIndex(existingTask) >= 0);
                assertTrue(findTaskIndex(newTask) >= 0);
            }),

            createTest("TC30 - Verify final task list", () -> {
                assertTrue(getTasks().size() > 0);

                assertEquals(
                        "Tasks: " + getTasks().size(),
                        getCounter()
                );

                for (WebElement task : getTasks()) {
                    assertFalse(
                            task.findElement(By.tagName("span"))
                                    .getText().isBlank()
                    );
                }
            })
        );
    }
}
