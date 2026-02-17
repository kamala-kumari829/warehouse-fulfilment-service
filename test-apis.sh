#!/bin/bash
# API Testing Script - Execute to verify all endpoints

BASE_URL="http://localhost:8080"

echo "========================================="
echo "API Endpoint Testing"
echo "========================================="

# Test 1: Get all warehouses
echo -e "\n1. GET /warehouses"
curl -s -X GET "$BASE_URL/warehouses" \
  -H "Content-Type: application/json" \
  -w "\nStatus: %{http_code}\n"

# Test 2: Get all stores
echo -e "\n\n2. GET /store"
curl -s -X GET "$BASE_URL/store" \
  -H "Content-Type: application/json" \
  -w "\nStatus: %{http_code}\n"

# Test 3: Get all products
echo -e "\n\n3. GET /product"
curl -s -X GET "$BASE_URL/product" \
  -H "Content-Type: application/json" \
  -w "\nStatus: %{http_code}\n"

# Test 4: Create new warehouse
echo -e "\n\n4. POST /warehouses (Create)"
curl -s -X POST "$BASE_URL/warehouses" \
  -H "Content-Type: application/json" \
  -d '{
    "businessUnitCode": "TEST.WAR.CURL",
    "location": "AMSTERDAM-001",
    "capacity": 40,
    "stock": 15
  }' \
  -w "\nStatus: %{http_code}\n"

# Test 5: Create new store
echo -e "\n\n5. POST /store (Create)"
curl -s -X POST "$BASE_URL/store" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "TestStoreCurl",
    "quantityProductsInStock": 25
  }' \
  -w "\nStatus: %{http_code}\n"

# Test 6: Create new product
echo -e "\n\n6. POST /product (Create)"
curl -s -X POST "$BASE_URL/product" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "TestProductCurl",
    "stock": 100,
    "price": 29.99
  }' \
  -w "\nStatus: %{http_code}\n"

# Test 7: Test location validation (invalid location)
echo -e "\n\n7. POST /warehouses (Invalid Location)"
curl -s -X POST "$BASE_URL/warehouses" \
  -H "Content-Type: application/json" \
  -d '{
    "businessUnitCode": "TEST.INVALID.LOC",
    "location": "INVALID-LOCATION",
    "capacity": 40,
    "stock": 15
  }' \
  -w "\nStatus: %{http_code}\n"

# Test 8: Get warehouse assignments
echo -e "\n\n8. GET /warehouse-assignment"
curl -s -X GET "$BASE_URL/warehouse-assignment" \
  -H "Content-Type: application/json" \
  -w "\nStatus: %{http_code}\n"

echo -e "\n\n========================================="
echo "Testing Complete"
echo "========================================="
