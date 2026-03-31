#!/bin/bash
# ============================================
# Student Complaint Tracking System - Build Script
# ============================================

echo "=== Student Complaint Tracking System Build ==="
echo ""

# Check if MySQL JDBC driver exists
if [ ! -f "lib/mysql-connector-j-8.x.x.jar" ]; then
    echo "[!] MySQL JDBC driver not found in lib/"
    echo "    Download from: https://dev.mysql.com/downloads/connector/j/"
    echo "    Place in: lib/mysql-connector-j-8.x.x.jar"
    echo ""
fi

# Create output directory
mkdir -p out

# Find all Java files
find src -name "*.java" > sources.txt

# Compile
echo "[1/3] Compiling source files..."
javac -cp "lib/*" -d out @sources.txt

if [ $? -eq 0 ]; then
    echo "      Compilation successful!"
else
    echo "      Compilation FAILED!"
    rm sources.txt
    exit 1
fi

rm sources.txt

# Create JAR
echo "[2/3] Creating JAR..."
jar cfm StudentComplaintSystem.jar manifest.mf -C out .

echo "[3/3] Done!"
echo ""
echo "Run with: java -cp 'lib/*:StudentComplaintSystem.jar' com.complaint.Main"
