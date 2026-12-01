# Spring Boot Application - Liquibase Schema Fix Summary

## Problem
The book-producer-service application was failing to start due to Liquibase database schema initialization errors:
- **Error**: `ORA-00955: name is already used by an existing object`
- **Location**: Attempting to create `BOOKSTORE_SCHEMA.BOOK_SEQ` sequence
- The sequence and tables already existed in the Oracle database, but Liquibase tried to create them again

## Root Cause
The Liquibase changesets were attempting to create database objects unconditionally without checking if they already existed. When the application restarted or was redeployed, Liquibase would fail because:
1. The `BOOK_SEQ` sequence was already created
2. The `BOOKS` table was already created
3. Liquibase had no preconditions to check for existing objects

## Solution Applied
Modified the Liquibase XML schema files to use **preconditions** that gracefully handle existing database objects.

### Changes Made:

#### 1. `create-book-sequence.xml`
**File**: `src/main/resources/db/changelog/schema/create-book-sequence.xml`

Added `<preConditions>` wrapper with `onFail="MARK_RAN"`:
```xml
<changeSet id="create-book-sequence-001" author="sridhar">
    <preConditions onFail="MARK_RAN">
        <not>
            <sequenceExists sequenceName="BOOK_SEQ"/>
        </not>
    </preConditions>
    
    <createSequence
            sequenceName="BOOK_SEQ"
            startValue="1"
            incrementBy="1"
            minValue="1"
            cacheSize="20"/>
</changeSet>
```

**What it does**: 
- Checks if `BOOK_SEQ` sequence already exists
- If it exists, skips the creation and marks the changeset as executed (`MARK_RAN`)
- If it doesn't exist, creates it as normal

#### 2. `create-books-table.xml`
**File**: `src/main/resources/db/changelog/schema/create-books-table.xml`

Added `<preConditions>` wrapper with `onFail="MARK_RAN"`:
```xml
<changeSet id="create-books-table-002" author="sridhar">
    <preConditions onFail="MARK_RAN">
        <not>
            <tableExists tableName="BOOKS"/>
        </not>
    </preConditions>
    
    <createTable tableName="BOOKS">
        <!-- columns definition -->
    </createTable>
</changeSet>
```

**What it does**: 
- Checks if `BOOKS` table already exists
- If it exists, skips the creation and marks the changeset as executed (`MARK_RAN`)
- If it doesn't exist, creates it as normal

## Results
✅ **Application Successfully Started**
- Startup time: 10.335 seconds
- Tomcat initialized on port 8080
- Spring Data JPA repositories bootstrapped
- All beans created successfully
- Database connection established to Oracle BOOKSTORE_SCHEMA

## How Preconditions Work
The `<preConditions>` element with `onFail="MARK_RAN"` tells Liquibase:
1. **Check the condition** before executing the changeset
2. **If condition is met** (object doesn't exist): Execute the changeset
3. **If condition is not met** (object exists): Mark the changeset as executed without running it
4. **Continue startup** without throwing an error

## Benefits
- ✅ Handles existing database objects gracefully
- ✅ Prevents "object already exists" errors on application restart
- ✅ Idempotent schema migrations
- ✅ Compatible with multiple deployments
- ✅ No manual database cleanup needed

## Testing
The application was tested with `gradlew bootRun` and successfully:
1. Connected to the Oracle database
2. Evaluated Liquibase preconditions
3. Skipped already-existing schema objects
4. Started the application on port 8080
5. Exposed REST APIs (swagger-ui available)

