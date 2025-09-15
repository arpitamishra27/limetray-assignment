#!/bin/bash

# Food Delivery Service Setup Script
echo "Setting up Food Delivery Service..."

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install Java 17 or higher."
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "❌ Java version $JAVA_VERSION is not supported. Please install Java 17 or higher."
    exit 1
fi

echo "✅ Java version $JAVA_VERSION detected"

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven is not installed. Please install Maven 3.6 or higher."
    exit 1
fi

echo "✅ Maven detected"

# Check if MySQL is installed
if ! command -v mysql &> /dev/null; then
    echo "❌ MySQL is not installed. Please install MySQL 8.0 or higher."
    exit 1
fi

echo "✅ MySQL detected"

# Create databases
echo "Creating databases..."
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS food_delivery_db;"
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS food_delivery_db_dev;"

echo "Databases created"

# Build the application
echo "Building the application..."
mvn clean compile

if [ $? -eq 0 ]; then
    echo "Application built successfully"
else
    echo "Build failed"
    exit 1
fi

echo ""
echo "Setup completed successfully."
echo ""
echo "Next steps:"
echo "1. Update database credentials in src/main/resources/application.properties"
echo "2. Run the application: mvn spring-boot:run"
echo "3. Test the API at http://localhost:8080/api/orders"
echo ""
echo "For development with sample data:"
echo "mysql -u root -p food_delivery_db < src/main/resources/sample-data.sql"
echo ""
echo "Setup finished. Refer to the README for further instructions."
