# HELP.md — Quick Start Guide

This guide explains how to launch the project (backend + frontend), log in, and use the Swagger documentation.

---

## 1) Go to the project root directory

```bash
cd <project-folder>
```

> Replace `<project-folder>` with the root directory of the cloned repository.

---

## 2) Start the **Backend**

From the project root (or the folder containing the jar), run:

```bash
java -jar products-back-1.0.0.jar --spring.profiles.active=dev
```

> Make sure the file `products-back-1.0.0.jar` exists at the root directory, otherwise run `mvn clean package` and copy it from target directory.

---

## 3) Start the **Frontend**

From the project root:

```bash
cd front
npm install
npm start
```

> The first command (`npm install`) installs all required dependencies. Then, `npm start` runs the local development server.

---

## 4) Log in to the application

* You can use one of the **test accounts** shown on the login page, **or** create your own account.
* The **admin account** (allowed to create, edit, or delete products) is:

```
admin@guerinshop.com
```

---

## 5) Using the **Swagger** documentation

1. Start the **backend** (see step 2).
2. Open your browser at:

   ```
   http://localhost:8080/swagger-ui/index.html
   ```
3. In the **Authentication** section, execute the **Token API** to generate a JWT token.
4. Click the **Authorize** button at the top right of the Swagger page.
5. Paste the generated token in the authorization field and confirm.
6. You can now use the protected endpoints directly from Swagger.

---

## Troubleshooting

* **Backend doesn’t start?** Check that the jar file exists and that you’re using Java 17+.
* **Frontend doesn’t start?** Make sure you ran `npm install` before `npm start` in the `front` folder.
* **401/403 errors in Swagger?** Ensure you have generated a valid JWT token via the Token API and authorized it properly in Swagger.
