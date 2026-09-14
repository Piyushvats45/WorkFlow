# WorkFlow

A full-stack Jira-like project management and issue tracking application built with **React, Spring Boot, Spring Security, JWT, JPA, and MySQL**.

WorkFlow allows teams to manage projects, create and track issues, assign work to developers, collaborate through comments, and maintain an audit history of issue changes. The application implements role-based authorization for Admins, Managers, and Developers.

---

## Live Demo

**Frontend:**  
https://workflow-production-1d30.up.railway.app

**Backend API:**  
https://workflow-production-e7cd.up.railway.app

> The application is deployed using Railway with a separate frontend, backend, and MySQL database.

---

## Features

### Authentication & Authorization

- JWT-based authentication
- Secure password hashing using BCrypt
- Role-based access control
- Protected frontend routes
- Backend authorization for every protected operation
- Inactive users cannot log in
- Existing JWTs are rejected for deactivated users

### User Management

- Admin-only user creation
- Assign roles during user creation
- Support for:
  - ADMIN
  - MANAGER
  - DEVELOPER
- Soft deactivation of users
- Only active users are returned for assignment

### Project Management

- Create projects
- View projects
- Update projects
- Delete projects
- Transfer project ownership
- Display project owner
- Display issue count
- Project deletion automatically removes related issues, comments, and history

### Issue Management

- Create issues
- Update issues
- Delete issues
- Assign issues to users
- Change issue status
- Change issue priority
- Move issues between projects
- Track issue reporter and assignee
- Automatic issue history generation

### Comments

- Add comments to issues
- Update comments
- Delete comments
- Comments are associated with the authenticated user
- Users cannot modify another user's comments

### Issue History

The system automatically records important issue changes, including:

- Issue creation
- Title changes
- Description changes
- Status changes
- Priority changes
- Assignee changes
- Project changes

---

## Role-Based Permissions

| Operation | ADMIN | MANAGER | DEVELOPER |
|---|:---:|:---:|:---:|
| Create User | ✅ | ❌ | ❌ |
| Create Project | ✅ | ✅ | ❌ |
| Update Project | ✅ | Own Projects | ❌ |
| Delete Project | ✅ | Own Projects | ❌ |
| Transfer Ownership | ✅ | Own Projects | ❌ |
| Create Issue | ✅ Any Project | Own Projects | ❌ |
| Update Issue | ✅ | Own Projects | Assigned Issues |
| Delete Issue | ✅ | Own Projects | ❌ |
| Reassign Issue | ✅ | ✅ | ❌ |
| Move Issue | ✅ | Own Projects | ❌ |
| Add Comment | ✅ | ✅ | ✅ |
| Update Own Comment | ✅ | ✅ | ✅ |
| Update Others' Comments | ❌ | ❌ | ❌ |

> Backend authorization is the source of truth. Frontend restrictions are used primarily for user experience.

## Tech Stack

- React
- Tailwind CSS
- Spring Boot
- Spring Data JPA
- Spring Security
- MySQL