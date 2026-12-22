# TEST EXECUTION REPORT
## Web Application Testing with Selenium WebDriver

### 1. Project Information

- Project: To-do List Web Application
- Testing Tool: Selenium WebDriver
- Programming Language: Java
- Testing Framework: JUnit 5
- Build Tool: Maven
- Browser: Google Chrome

### 2. Testing Objective

The objective is to verify that the To-do List web application works correctly through automated browser testing.

### 3. Test Scope

The testing covers:

- Adding new tasks
- Input validation
- Handling special characters and spaces
- Completing and unchecking tasks
- Moving completed tasks
- Deleting tasks
- Updating task counters
- Maintaining the task list

### 4. Test Cases

| ID | Test Case |
|---|---|
| TC01 | Add a new task |
| TC02 | Add Mandarin vocabulary task |
| TC03 | Add English worksheet task |
| TC04 | Remove extra spaces from task name |
| TC05 | Handle special characters |
| TC06 | Add task containing numbers |
| TC07 | Add a long task name |
| TC08 | Reject whitespace-only task |
| TC09 | Reject empty task |
| TC10 | Display empty task error message |
| TC11 | Clear error after valid input |
| TC12 | Clear input after adding task |
| TC13 | Add task using Enter key |
| TC14 | Reject whitespace using Enter key |
| TC15 | Mark task as completed |
| TC16 | Move completed task to bottom |
| TC17 | Uncheck a completed task |
| TC18 | Keep counter unchanged after completion |
| TC19 | Delete a task |
| TC20 | Display delete confirmation |
| TC21 | Delete a completed task |
| TC22 | Delete selected task only |
| TC23 | Verify task counter |
| TC24 | Increase counter after adding task |
| TC25 | Decrease counter after deleting task |
| TC26 | Count completed tasks |
| TC27 | Add task when another task is completed |
| TC28 | Add task after deleting another task |
| TC29 | Preserve existing tasks |
| TC30 | Verify final task list |

### 5. Test Execution Results

| Metric | Result |
|---|---:|
| Total Test Cases | 30 |
| Passed | 30 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |
| Execution Time | 125.2 seconds |

**Overall Result: PASS (30/30)**

### 6. Conclusion

All 30 automated test cases passed successfully.

The test execution confirmed that the main functions of the To-do List web application operated as expected under the tested scenarios.

Selenium WebDriver successfully automated browser interactions and verified the application behavior.
