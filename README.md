
# UMAdminTool

A command-line Java utility to administer **webMethods Universal Messaging** (UM) servers using the **nAdminAPI**.  
Supports creation and deletion of queues, channels, clusters, and realms, as well as importing realm configurations from XML.

---

## 🚀 Features

- ✅ Create/delete:
  - Channels
  - Queues
  - Clusters
  - Realm nodes in a cluster
- 📥 Import a realm configuration from an **Enterprise Manager-exported XML**
- 📄 Supports input via:
  - `.properties` config file
  - Environment variables

---

## 🧱 Prerequisites

- Java 8+
- [Maven](https://maven.apache.org/)
- Universal Messaging libraries:
  - Place `nAdminAPI.jar` from your UM installation into `lib/nAdminAPI.jar`

---

## 📦 Build the Project

```bash
# From project root
mvn clean package
```

---

## 📄 Usage

You can run the tool using either a `.properties` configuration file or environment variables.

---

### 🔧 CLI: Using a Properties Config

#### Example `config.properties`:

```properties
url=nsp://localhost:9000
action=create
type=channel
name=TestChannel
folder=/demo
```

Run it:

```bash
java -jar target/um-admin-tool-1.0-SNAPSHOT.jar --config config.properties
```

---

### 🌿 CLI: Using Environment Variables

```bash
export UM_URL=nsp://localhost:9000
export UM_ACTION=create
export UM_TYPE=queue
export UM_NAME=myQueue
export UM_FOLDER=/demo

java -jar target/um-admin-tool-1.0-SNAPSHOT.jar
```

---

## 🛠 Actions and Parameters

| Action         | Type       | Additional Required Params        |
|----------------|------------|-----------------------------------|
| `create`       | `channel`  | `name`, `folder` (optional)       |
| `create`       | `queue`    | `name`, `folder` (optional)       |
| `create`       | `cluster`  | *(none)*                          |
| `create`       | `realm`    | `realmUrl`                        |
| `delete`       | `channel`  | `name`, `folder` (optional)       |
| `delete`       | `queue`    | `name`, `folder` (optional)       |
| `delete`       | `cluster`  | *(none)*                          |
| `delete`       | `realm`    | `realmUrl`                        |
| `import-realm` | *(none)*   | `xmlFile`, `replace` (optional)   |

---

## 📁 Project Structure

```
um-admin-tool/
├── pom.xml
├── lib/
│   └── nAdminAPI.jar
├── src/
│   └── main/java/com/example/umadmin/
│       └── UMAdminTool.java
├── config.properties
└── README.md
```

---

## 📓 Notes

- Ensure the realm is reachable via `nsp://` or `nhp://` protocol.
- The tool requires administrative access rights.
