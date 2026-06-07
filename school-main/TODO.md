# TODO List for Adding Principal and Teacher Features

## Step 1: Create Principal Model
- Create Principal.java in model package with fields: id, name, email, mobile, role. ✅

## Step 2: Create Teacher Model
- Create Teacher.java in model package with fields: id, name, email, mobile, subjects. ✅

## Step 3: Update SchoolController for Principal CRUD
- Add endpoints: /principals (list), /add-principal (form), /add-principal (post), /edit-principal/{id} (form), /update-principal (post), /delete-principal/{id}. ✅

## Step 4: Update SchoolController for Teacher CRUD
- Add endpoints: /teachers (list), /add-teacher (form), /add-teacher (post), /edit-teacher/{id} (form), /update-teacher (post), /delete-teacher/{id}.

## Step 5: Add Principal Dashboard Endpoint
- Add /principal/dashboard to view all students and teachers.

## Step 6: Create Thymeleaf Templates for Principal
- principal.html (list principals)
- add-principal.html
- edit-principal.html

## Step 7: Create Thymeleaf Templates for Teacher
- teacher.html (list teachers)
- add-teacher.html
- edit-teacher.html

## Step 8: Test Implementation
- Run the app and test all new endpoints.
- Verify CRUD operations for principal and teacher.
- Test principal dashboard access to students and teachers.
- Check for edge cases like invalid inputs, database errors.
