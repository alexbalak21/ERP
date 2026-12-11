# Role-Based Access Control (RBAC) in Sage X3

Role-Based Access Control (RBAC) in Sage X3 operates through a multi-layered security architecture that separates technical login administration from functional ERP permissions and row-level data filtering. Unlike simpler systems where a single "Role" controls everything, Sage X3 distributes RBAC across two distinct modules: the **Administration module** (web/Syracuse layer) and the **Setup module** (X3 application folder layer).

---

## Layer 1: Technical & UI Access (Administration Module)

Managed under `Administration > Users` and `Administration > Security`, this layer governs authentication, workspace layouts, and Syracuse-level security.

* **Users & Groups:** Users are authenticated via native passwords, LDAP/Active Directory, or OAuth2/SAML. Users are placed into **Groups** (`Administration > Users > Groups`), which link them to specific X3 endpoints (folders) and assign their primary Role.
* **Administration Roles:** Created under `Administration > Security > Roles` (or `Administration > Administration > Roles`), these roles define the user's interface experience—specifically which **Navigation Pages** and **Landing Pages** (dashboards) they see upon login.
* **Security Profiles:** Each Administration Role can be linked to one **Security Profile**. Security profiles dictate CRUD (Create, Read, Update, Delete) and Execution rights on web entities, API endpoints, and administrative resources. If a role has no security profile attached, no Syracuse-level restrictions apply.

---

## Layer 2: Functional Access (Setup Module)

Managed inside the specific X3 folder under `Setup > Users`, this layer controls what ERP transactions, screens, and buttons a user can access.

* **Menu Profiles (`GESAMP`):** Configured under `Setup > Users > Menu profile`, this controls UI visibility within the X3 navigation menu. By duplicating a master profile (like `ADMIN`) and stripping away irrelevant modules or sub-menus, administrators ensure users only see functions relevant to their job.
* **Function Profiles (`GESAFT`):** Configured under `Setup > Users > Function profile`, this is the core functional RBAC engine. For every ERP function code (e.g., `GESSOH` for Sales Orders), the Function Profile defines:
  * **Action Rights:** Whether the user can Create, Modify, Delete, or Inquire.
  * **Site Restrictions:** Whether access to that specific function applies to *All Sites*, a *Group of Sites*, or is *Restricted by User Site*.
  * **Option Codes:** Specific sub-actions within a screen (e.g., allowing a user to enter a purchase order, while blocking the "Approve" or "Close" button).

---

## Layer 3: Granular & Row-Level Data Security

Even when two users share the same Function Profile, Sage X3 enforces strict data-level segregation using three additional mechanisms:

* **Access Codes (`GESACC`):** Assigned to specific fields, tabs, parameter values, or individual master records (like sensitive GL accounts or confidential supplier records). A user only sees or edits the protected field/record if that exact Access Code is listed in their X3 User record (`Setup > Users > Users`) with Read/Modify flags enabled.
* **Functional Roles (`GESARL`):** Distinct from Administration Roles, Functional Roles filter database rows dynamically. Defined in Miscellaneous Table 60 (e.g., Sales Rep, Buyer, Account Manager), a role code is mapped to a specific database field on an object (such as the `REP` field on Customer records). When a user is assigned a specific code (e.g., Sales Rep `001`) in their User record, X3 automatically filters all queries and screens so they only see customers and orders tied to `001`.
* **Site & Company Authorizations:** On the X3 User record, administrators define which Companies and Sites the user can operate in. Combined with the Function Profile settings, this prevents a warehouse clerk in Paris from viewing or posting stock movements for a facility in Lyon.

---

## Runtime Permission Evaluation Flow

When a user attempts to open a record or execute an action in Sage X3, the system evaluates permissions sequentially:

1. **Authentication & Endpoint:** Does the user's Group grant access to this X3 folder, and does their Security Profile allow the web request?
2. **Menu & Function Check:** Is the function visible in their Menu Profile, and does their Function Profile grant the requested action (e.g., Modify)?
3. **Site Check:** Is the user authorized for the Site tied to the transaction?
4. **Row & Field Filter:** Does the record match the user's Functional Role criteria (e.g., assigned Sales Rep), and does the user hold the required Access Codes for restricted fields?

---

## Summary Comparison

| Security Component | Module Location | Primary Function | Granularity Level |
| :--- | :--- | :--- | :--- |
| **Groups** | `Administration > Users` | Links users to endpoints/folders and assigns an Admin Role | System / Folder |
| **Admin Roles & Security Profiles** | `Administration > Security` | Controls landing pages, dashboards, and Syracuse CRUD/API rights | Portal / Web Entity |
| **Menu Profile** | `Setup > Users` | Hides or displays modules and functions in the navigation tree | UI Navigation |
| **Function Profile** | `Setup > Users` | Grants Create, Read, Update, Delete, and button options per function | Screen / Action |
| **Functional Roles (`GESARL`)** | `Setup > Users` | Filters visible database records based on user attributes (e.g., Sales Rep) | Database Row |
| **Access Codes (`GESACC`)** | `Setup > Users` | Locks specific screen fields, tabs, or sensitive master records | Field / Record |
