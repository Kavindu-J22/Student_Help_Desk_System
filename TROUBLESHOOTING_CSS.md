# CSS Not Showing - Troubleshooting Guide

## Problem
The CSS styles are not appearing on the pages even after the build.

## Root Causes Identified

### 1. ✅ Multiple Java Processes Running
**Issue:** Old application instances were still running with the old CSS.

**Solution:**
```bash
# Stop all Java processes
taskkill /F /IM java.exe

# Or use PowerShell
Stop-Process -Name java -Force
```

### 2. ✅ Application Not Restarted After Build
**Issue:** The application needs to be restarted to load the new CSS.

**Solution:**
```bash
# Stop the application (Ctrl+C in the terminal)
# Then restart it
java -jar target/student-help-desk-0.0.1-SNAPSHOT.jar
```

### 3. ⚠️ Browser Cache
**Issue:** Browser is showing cached version of the pages.

**Solution:**
- **Hard Refresh:** Press `Ctrl + F5` (Windows) or `Cmd + Shift + R` (Mac)
- **Clear Cache:** 
  - Chrome: `Ctrl + Shift + Delete` → Clear cached images and files
  - Firefox: `Ctrl + Shift + Delete` → Clear cache
  - Edge: `Ctrl + Shift + Delete` → Clear cached data

### 4. ⚠️ Thymeleaf Template Cache
**Issue:** Thymeleaf might be caching templates in development.

**Solution:** Add to `application.properties`:
```properties
spring.thymeleaf.cache=false
```

## Step-by-Step Fix

### Method 1: Use the Batch File (Easiest)

1. **Double-click** `RESTART_APPLICATION.bat`
2. Wait for the build to complete
3. Application will start automatically
4. Open browser and go to `http://localhost:8080`
5. **Hard refresh** the page: `Ctrl + F5`

### Method 2: Manual Steps

#### Step 1: Stop All Java Processes
```bash
# Windows Command Prompt
taskkill /F /IM java.exe

# Windows PowerShell
Stop-Process -Name java -Force
```

#### Step 2: Clean and Rebuild
```bash
mvn clean package -DskipTests
```

#### Step 3: Start Application
```bash
java -jar target/student-help-desk-0.0.1-SNAPSHOT.jar
```

#### Step 4: Clear Browser Cache
- Press `Ctrl + F5` to hard refresh
- Or clear browser cache completely

#### Step 5: Verify CSS is Loaded
1. Open browser DevTools (F12)
2. Go to "Network" tab
3. Refresh the page
4. Check if `layout.html` is loaded
5. Look for the `<style>` tag in the HTML source

## Verification Steps

### 1. Check if CSS is in the Build
```bash
# Check if layout.html has the CSS
type target\classes\templates\layout.html | findstr "gradient"
```

You should see lines with gradient CSS like:
```
background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
```

### 2. Check Application Logs
Look for these lines in the console:
```
Started StudentHelpDeskApplication in X seconds
Tomcat started on port(s): 8080
```

### 3. Check Browser Console
1. Open DevTools (F12)
2. Go to "Console" tab
3. Look for any CSS errors
4. Check if there are 404 errors for CSS files

### 4. Inspect Element
1. Right-click on any element (like a card or button)
2. Select "Inspect"
3. Check the "Styles" panel
4. Look for the gradient styles

## Expected Results

After following the steps, you should see:

### Sidebar
- **Purple gradient background** (#667eea → #764ba2)
- **Smooth hover effects** on navigation links

### Cards
- **Rounded corners** (12px)
- **Box shadows** (0 2px 8px)
- **Hover lift effect** (translateY(-3px))

### Buttons
- **Gradient backgrounds** for primary buttons
- **Hover effects** with lift animation
- **Rounded corners** (8px)

### Statistics Cards
- **Colorful gradients** (purple, green, pink, blue)
- **Hover effects** with colored shadows

### Tables
- **Gradient headers** (light gray gradient)
- **Row hover effects** (scale and background color)

### Badges
- **Color-coded** (priority and status)
- **Box shadows** for depth

## Common Issues and Solutions

### Issue 1: "Port 8080 already in use"
**Solution:**
```bash
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process (replace PID with actual process ID)
taskkill /F /PID <PID>
```

### Issue 2: CSS Shows in Source but Not Applied
**Solution:**
1. Check browser console for CSS errors
2. Verify CSS syntax is correct
3. Clear browser cache completely
4. Try incognito/private browsing mode

### Issue 3: Only Some Styles Are Applied
**Solution:**
1. Check CSS specificity conflicts
2. Verify Bootstrap is loaded before custom CSS
3. Check for JavaScript errors blocking rendering

### Issue 4: Styles Work on Some Pages but Not Others
**Solution:**
1. Verify all pages use `layout:decorate="~{layout}"`
2. Check if pages have their own `<style>` tags overriding
3. Verify Thymeleaf layout dialect is working

## Testing Checklist

After restart, test these pages:

### Admin Pages
- [ ] Admin Dashboard - Check statistics cards have gradients
- [ ] Add New Staff - Check form inputs have focus states
- [ ] Create Category - Check card header has gradient
- [ ] Categories List - Check table has gradient header
- [ ] All Tickets - Check badges are color-coded

### Staff Pages
- [ ] Staff Dashboard - Check statistics cards
- [ ] All Tickets - Check table styling

### Student Pages
- [ ] My Dashboard - Check welcome banner and cards
- [ ] Create Ticket - Check form styling
- [ ] My Tickets - Check table and badges

## Quick Visual Test

Open any page and check:

1. **Sidebar** - Should have purple gradient background
2. **Cards** - Should have rounded corners and shadows
3. **Buttons** - Should have gradient backgrounds
4. **Hover Effects** - Elements should lift up on hover
5. **Badges** - Should be colorful with shadows

## If Still Not Working

### Check Application Properties
Verify `src/main/resources/application.properties`:
```properties
# Disable Thymeleaf cache for development
spring.thymeleaf.cache=false

# Enable template reloading
spring.thymeleaf.prefix=classpath:/templates/
spring.thymeleaf.suffix=.html
```

### Verify File Structure
```
src/main/resources/templates/
├── layout.html          ← Must have the CSS
├── admin/
│   ├── dashboard.html
│   ├── create-staff.html
│   └── ...
├── staff/
│   └── ...
└── student/
    └── ...
```

### Check Thymeleaf Layout
Each page should have:
```html
<!DOCTYPE html>
<html lang="en" 
      xmlns:th="http://www.thymeleaf.org" 
      xmlns:layout="http://www.ultraq.net.nz/thymeleaf/layout" 
      layout:decorate="~{layout}">
```

### Rebuild from Scratch
```bash
# Clean everything
mvn clean

# Delete target folder
rmdir /s /q target

# Rebuild
mvn package -DskipTests

# Restart
java -jar target/student-help-desk-0.0.1-SNAPSHOT.jar
```

## Contact Information

If the issue persists after following all steps:

1. Check the console logs for errors
2. Verify the build was successful
3. Check browser console for JavaScript errors
4. Try a different browser
5. Verify Java version (should be 17+)

## Success Indicators

✅ **CSS is working if you see:**
- Purple gradient sidebar
- Rounded cards with shadows
- Gradient buttons
- Colorful statistics cards
- Professional table headers
- Color-coded badges
- Smooth hover effects

❌ **CSS is NOT working if you see:**
- Plain white sidebar
- Flat cards without shadows
- Plain blue buttons
- No hover effects
- Basic table headers
- Plain badges

## Final Notes

- Always **stop old processes** before starting new ones
- Always **hard refresh** the browser after changes
- Always **rebuild** after CSS changes
- Check **browser console** for errors
- Use **incognito mode** to test without cache

---

**Current Status:** CSS has been properly added to `src/main/resources/templates/layout.html` and built into `target/classes/templates/layout.html`. The application just needs to be restarted with the new build and browser cache cleared.

