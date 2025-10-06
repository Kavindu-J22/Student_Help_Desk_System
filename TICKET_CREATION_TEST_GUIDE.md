# Testing Guide for Ticket Creation Fix

## ⚠️ IMPORTANT: Application Restart Required

The Java code has been modified. You MUST restart the application for changes to take effect.

## Quick Restart Instructions

### Find and Kill the Current Process
```powershell
# Find the process ID
netstat -ano | findstr :8080

# Kill the process (replace 17192 with your actual PID)
taskkill /F /PID 17192
```

### Start the Application
```powershell
mvn spring-boot:run
```

Or if you're using an IDE, simply stop and restart the application.

---

## Test Ticket Creation

### 1. Login as Student
- Go to `http://localhost:8080`
- Login with student credentials

### 2. Create a New Ticket

**Navigate to:** Tickets → Create New Ticket

**Fill in the form:**
- **Title**: "Cannot access course materials" (minimum 5 characters)
- **Priority**: Select "HIGH"
- **Category**: Select any category (e.g., "Technical Support") - **REQUIRED**
- **Urgency Level**: Select "High" (optional)
- **Description**: "I am unable to access the course materials for CS101. When I click on the link, I get a 404 error." (minimum 10 characters)
- **Contact Email**: "student@example.com" (optional)
- **Contact Phone**: "+1234567890" (optional)

**Click:** Submit Ticket

### 3. Expected Results

✅ **Success Indicators:**
- Redirected to tickets list page
- Success message: "Ticket created successfully!"
- New ticket appears in the list
- All fields are correctly displayed

❌ **If you see errors:**
- Check console logs
- Verify you selected a category
- Ensure all required fields are filled

### 4. Verify in Database

```sql
SELECT 
    t.id,
    t.title,
    t.priority,
    t.status,
    c.name as category_name,
    u.username,
    t.contact_email,
    t.contact_phone,
    t.urgency_level,
    t.created_at
FROM tickets t
LEFT JOIN categories c ON t.category_id = c.id
LEFT JOIN users u ON t.user_id = u.id
ORDER BY t.created_at DESC
LIMIT 1;
```

### 5. Check Console Logs

Look for these messages in the application console:

```
=== CREATE TICKET DEBUG ===
Ticket Title: Cannot access course materials
Category ID param: 1
Fetching category by ID: 1
Category set: Technical Support

=== TicketService.createTicket ===
User set: student1
Saving ticket with details:
  Title: Cannot access course materials
  Category: Technical Support
  User: student1
  Contact Email: student@example.com
  Contact Phone: +1234567890
  Urgency Level: High
Ticket saved successfully with ID: 123
```

---

## Test Cases

### ✅ Test Case 1: Complete Ticket
- All fields filled
- Should save successfully

### ✅ Test Case 2: Required Fields Only
- Title, Description, Priority, Category
- Should save successfully

### ❌ Test Case 3: Missing Category
- Don't select a category
- Should show error: "Category is required"

### ❌ Test Case 4: Short Title
- Title with less than 5 characters
- Should show error: "Title must be between 5 and 200 characters"

### ❌ Test Case 5: Short Description
- Description with less than 10 characters
- Should show error: "Description must be between 10 and 2000 characters"

---

## What Was Fixed

### Problem
Students couldn't create tickets because:
1. Validation ran BEFORE the category was set
2. Category was null during validation
3. Validation failed with "Category is required"

### Solution
1. Removed automatic validation (`@Valid` annotation)
2. Set category BEFORE validation
3. Implemented manual validation
4. Added detailed logging

### Files Changed
- `src/main/java/com/helpdesk/controller/StudentController.java`
- `src/main/java/com/helpdesk/service/TicketService.java`

---

## Troubleshooting

### Issue: Still getting "Category is required" error

**Check:**
1. Did you restart the application?
2. Did you select a category from the dropdown?
3. Are there active categories in the database?

**Verify categories exist:**
```sql
SELECT * FROM categories WHERE active = true;
```

### Issue: Ticket created but fields are NULL

**Check console logs to see which fields are missing**

**Verify form binding:**
- Title: `th:field="*{title}"`
- Description: `th:field="*{description}"`
- Priority: `th:field="*{priority}"`
- Category: `name="categoryId"` (handled separately)

### Issue: "User is required" error

**Check:**
1. Are you logged in?
2. Is the session valid?
3. Check console for "WARNING: No current user found!"

---

## Success Criteria

The fix is working if:
- ✅ Students can create tickets
- ✅ All fields save to database
- ✅ Validation works correctly
- ✅ Success message appears
- ✅ Ticket appears in list
- ✅ Console shows detailed logs

---

## Next Steps

1. **Test with multiple students**
2. **Test with different categories**
3. **Test edge cases** (long text, special characters)
4. **Remove debug logging** for production (optional)

---

## Need Help?

If issues persist:
1. Check console logs for errors
2. Verify database schema
3. Review `TICKET_CREATION_BUG_FIX.md` for detailed explanation
4. Check that Maven compilation was successful

