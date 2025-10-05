# CSS Classes Reference Guide

## Quick Reference for All CSS Classes and Their Effects

### Statistics Cards

#### `.stat-card` (Primary Purple)
```css
background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
color: white;
```
**Hover Effect:** Lifts up 5px with purple shadow

#### `.stat-card-success` (Green)
```css
background: linear-gradient(135deg, #56ab2f 0%, #a8e6cf 100%);
```
**Hover Effect:** Lifts up 5px with green shadow

#### `.stat-card-warning` (Pink/Red)
```css
background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
```
**Hover Effect:** Lifts up 5px with pink shadow

#### `.stat-card-info` (Blue)
```css
background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
```
**Hover Effect:** Lifts up 5px with blue shadow

### Priority Badges

#### `.priority-low`
```css
background-color: #28a745; /* Green */
box-shadow: 0 2px 4px rgba(40, 167, 69, 0.3);
```

#### `.priority-medium`
```css
background-color: #ffc107; /* Yellow */
color: #212529; /* Dark text for contrast */
box-shadow: 0 2px 4px rgba(255, 193, 7, 0.3);
```

#### `.priority-high`
```css
background-color: #fd7e14; /* Orange */
box-shadow: 0 2px 4px rgba(253, 126, 20, 0.3);
```

#### `.priority-urgent`
```css
background-color: #dc3545; /* Red */
box-shadow: 0 2px 4px rgba(220, 53, 69, 0.3);
```

### Status Badges

#### `.status-open`
```css
background-color: #17a2b8; /* Cyan */
box-shadow: 0 2px 4px rgba(23, 162, 184, 0.3);
```

#### `.status-in-progress` or `.status-in_progress`
```css
background-color: #ffc107; /* Yellow */
color: #212529;
box-shadow: 0 2px 4px rgba(255, 193, 7, 0.3);
```

#### `.status-resolved`
```css
background-color: #28a745; /* Green */
box-shadow: 0 2px 4px rgba(40, 167, 69, 0.3);
```

#### `.status-closed`
```css
background-color: #6c757d; /* Gray */
box-shadow: 0 2px 4px rgba(108, 117, 125, 0.3);
```

### Button Classes

#### `.btn-primary`
```css
background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
box-shadow: 0 2px 4px rgba(102, 126, 234, 0.3);
border: none;
```
**Hover Effect:** Reverse gradient + lift 2px + stronger shadow

#### `.btn-outline-primary`
```css
border: 2px solid #667eea;
color: #667eea;
```
**Hover Effect:** Gradient background + white text + lift 2px

#### `.btn-secondary`
```css
background: #6c757d;
```
**Hover Effect:** Darker background + lift 2px

#### `.btn-outline-secondary`
```css
border: 2px solid #6c757d;
color: #6c757d;
```
**Hover Effect:** Gray background + white text + lift 2px

### Card Classes

#### `.card`
```css
border: none;
border-radius: 12px;
box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
background: white;
margin-bottom: 1.5rem;
```
**Hover Effect:** Stronger shadow + lift 3px

#### `.card-header`
```css
background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
border-bottom: 2px solid #dee2e6;
padding: 1rem 1.25rem;
border-radius: 12px 12px 0 0;
```

#### `.card-header.bg-primary`
```css
background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
color: white;
border-bottom: none;
```

### Form Classes

#### `.form-control`
```css
border: 2px solid #e9ecef;
border-radius: 8px;
padding: 0.625rem 0.875rem;
```
**Focus Effect:** Purple border + purple shadow

#### `.form-select`
```css
border: 2px solid #e9ecef;
border-radius: 8px;
padding: 0.625rem 0.875rem;
```
**Focus Effect:** Purple border + purple shadow

#### `.form-label`
```css
font-weight: 600;
color: #495057;
margin-bottom: 0.5rem;
```

### Table Classes

#### `.table th`
```css
background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
font-weight: 600;
color: #495057;
text-transform: uppercase;
font-size: 0.85rem;
letter-spacing: 0.5px;
padding: 1rem;
```

#### `.table td`
```css
padding: 1rem;
vertical-align: middle;
```

#### `.table-hover tbody tr:hover`
```css
background-color: rgba(102, 126, 234, 0.05);
transform: scale(1.01);
```

### Alert Classes

#### `.alert`
```css
border-radius: 10px;
border: none;
padding: 1rem 1.25rem;
box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
```

#### `.alert-info`
```css
background: linear-gradient(135deg, #d1ecf1 0%, #bee5eb 100%);
color: #0c5460;
```

#### `.alert-success`
```css
background: linear-gradient(135deg, #d4edda 0%, #c3e6cb 100%);
color: #155724;
```

#### `.alert-danger`
```css
background: linear-gradient(135deg, #f8d7da 0%, #f5c6cb 100%);
color: #721c24;
```

### Sidebar Classes

#### `.sidebar`
```css
min-height: 100vh;
background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1);
```

#### `.sidebar .nav-link`
```css
color: rgba(255,255,255,0.85);
padding: 0.85rem 1.25rem;
margin: 0.35rem 0.5rem;
border-radius: 0.75rem;
font-weight: 500;
```
**Hover Effect:** White text + lighter background + slide right 5px + shadow

### Pagination Classes

#### `.page-link`
```css
border: 2px solid #e9ecef;
color: #667eea;
border-radius: 8px;
margin: 0 0.25rem;
font-weight: 500;
```
**Hover Effect:** Gradient background + white text + lift 2px

#### `.page-item.active .page-link`
```css
background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
border-color: #667eea;
```

### Modal Classes

#### `.modal-content`
```css
border-radius: 12px;
border: none;
box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
```

#### `.modal-header`
```css
background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
border-bottom: 2px solid #dee2e6;
border-radius: 12px 12px 0 0;
```

### Badge Classes

#### `.badge`
```css
font-size: 0.75rem;
padding: 0.5em 0.85em;
border-radius: 6px;
font-weight: 600;
letter-spacing: 0.3px;
```

### Layout Classes

#### `.main-content`
```css
background-color: #f5f7fa;
min-height: 100vh;
padding: 1.5rem;
```

#### `.border-bottom`
```css
border-bottom: 3px solid #e9ecef;
padding-bottom: 1rem;
margin-bottom: 1.5rem;
```

### Typography Classes

#### `.h2`
```css
color: #2c3e50;
font-weight: 700;
```

#### `.navbar-brand`
```css
font-weight: 700;
font-size: 1.5rem;
letter-spacing: 0.5px;
```

### Animation Classes

#### `@keyframes fadeIn`
```css
from {
    opacity: 0;
    transform: translateY(20px);
}
to {
    opacity: 1;
    transform: translateY(0);
}
```
**Applied to:** `.card`, `.alert`
**Duration:** 0.5s ease

#### `@keyframes slideIn`
```css
from {
    opacity: 0;
    transform: translateX(-20px);
}
to {
    opacity: 1;
    transform: translateX(0);
}
```
**Applied to:** `.sidebar .nav-link`
**Duration:** 0.3s ease

## Usage Examples

### Creating a Statistics Card
```html
<div class="card stat-card">
    <div class="card-body">
        <h4>100</h4>
        <p>Total Tickets</p>
    </div>
</div>
```

### Creating a Priority Badge
```html
<span class="badge priority-high">HIGH</span>
```

### Creating a Status Badge
```html
<span class="badge status-open">OPEN</span>
```

### Creating a Primary Button
```html
<button class="btn btn-primary">
    <i class="fas fa-save me-2"></i>Save
</button>
```

### Creating a Form Input
```html
<div class="mb-3">
    <label for="name" class="form-label">Name</label>
    <input type="text" class="form-control" id="name">
</div>
```

### Creating a Professional Table
```html
<div class="table-responsive">
    <table class="table table-hover">
        <thead>
            <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Status</th>
            </tr>
        </thead>
        <tbody>
            <tr>
                <td>1</td>
                <td>John Doe</td>
                <td><span class="badge status-open">OPEN</span></td>
            </tr>
        </tbody>
    </table>
</div>
```

## Color Palette Reference

### Primary Colors
- `#667eea` - Primary Purple
- `#764ba2` - Secondary Purple
- `#2c3e50` - Dark Text
- `#495057` - Medium Text

### Background Colors
- `#f5f7fa` - Main Background
- `#ffffff` - Card Background
- `#f8f9fa` - Light Gray
- `#e9ecef` - Border Gray

### Status Colors
- `#28a745` - Success Green
- `#ffc107` - Warning Yellow
- `#dc3545` - Danger Red
- `#17a2b8` - Info Cyan
- `#6c757d` - Secondary Gray

### Gradient Combinations
- Primary: `#667eea` → `#764ba2`
- Success: `#56ab2f` → `#a8e6cf`
- Warning: `#f093fb` → `#f5576c`
- Info: `#4facfe` → `#00f2fe`

## Tips for Developers

1. **Always use gradient backgrounds for primary elements**
2. **Add box-shadows to badges for depth**
3. **Use transform for hover effects (better performance)**
4. **Maintain consistent border-radius (8px for buttons, 12px for cards)**
5. **Use 2px borders for form controls**
6. **Apply animations to enhance user experience**
7. **Keep consistent spacing (1.5rem for margins)**
8. **Use font-weight 600 for labels, 500 for body text**
9. **Add hover effects to all interactive elements**
10. **Test responsive design on multiple screen sizes**

