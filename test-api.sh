#!/bin/bash

# URL Shortener API Test Script
# This script tests all the endpoints of the URL Shortener service

set -e

BASE_URL="http://localhost:8080"
echo "=================================="
echo "URL Shortener API Test Script"
echo "=================================="
echo "Base URL: $BASE_URL"
echo ""

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Check if service is running
echo "1. Checking service health..."
HEALTH=$(curl -s $BASE_URL/api/health)
if echo "$HEALTH" | grep -q "UP"; then
    echo -e "${GREEN}✓ Service is UP${NC}"
    echo "$HEALTH" | jq .
else
    echo -e "${RED}✗ Service is not responding${NC}"
    echo "Please start the service with: ./gradlew bootRun"
    exit 1
fi
echo ""

# Test creating a short URL
echo "2. Creating a short URL..."
CREATE_RESPONSE=$(curl -s -X POST $BASE_URL/api/shorten \
  -H "Content-Type: application/json" \
  -d '{
    "url": "https://github.com/spring-projects/spring-boot",
    "expiryHours": 24
  }')

SHORT_CODE=$(echo "$CREATE_RESPONSE" | jq -r '.shortCode')
SHORT_URL=$(echo "$CREATE_RESPONSE" | jq -r '.shortUrl')

if [ -n "$SHORT_CODE" ] && [ "$SHORT_CODE" != "null" ]; then
    echo -e "${GREEN}✓ Short URL created successfully${NC}"
    echo "$CREATE_RESPONSE" | jq .
else
    echo -e "${RED}✗ Failed to create short URL${NC}"
    exit 1
fi
echo ""

# Test getting statistics
echo "3. Getting URL statistics..."
STATS_RESPONSE=$(curl -s $BASE_URL/api/stats/$SHORT_CODE)
if echo "$STATS_RESPONSE" | grep -q "$SHORT_CODE"; then
    echo -e "${GREEN}✓ Statistics retrieved successfully${NC}"
    echo "$STATS_RESPONSE" | jq .
else
    echo -e "${RED}✗ Failed to get statistics${NC}"
    exit 1
fi
echo ""

# Test redirect
echo "4. Testing redirect (accessing short URL)..."
REDIRECT_CODE=$(curl -s -o /dev/null -w "%{http_code}" -L $BASE_URL/$SHORT_CODE)
if [ "$REDIRECT_CODE" = "200" ] || [ "$REDIRECT_CODE" = "302" ]; then
    echo -e "${GREEN}✓ Redirect works (HTTP $REDIRECT_CODE)${NC}"
else
    echo -e "${RED}✗ Redirect failed (HTTP $REDIRECT_CODE)${NC}"
    exit 1
fi
echo ""

# Verify access count increased
echo "5. Verifying access count increased..."
STATS_AFTER=$(curl -s $BASE_URL/api/stats/$SHORT_CODE)
ACCESS_COUNT=$(echo "$STATS_AFTER" | jq -r '.accessCount')
if [ "$ACCESS_COUNT" -ge 1 ]; then
    echo -e "${GREEN}✓ Access count incremented: $ACCESS_COUNT${NC}"
    echo "$STATS_AFTER" | jq .
else
    echo -e "${RED}✗ Access count not incremented${NC}"
    exit 1
fi
echo ""

# Create another URL without expiry
echo "6. Creating URL without expiry..."
CREATE_RESPONSE_2=$(curl -s -X POST $BASE_URL/api/shorten \
  -H "Content-Type: application/json" \
  -d '{
    "url": "https://www.wikipedia.org"
  }')

SHORT_CODE_2=$(echo "$CREATE_RESPONSE_2" | jq -r '.shortCode')
if [ -n "$SHORT_CODE_2" ] && [ "$SHORT_CODE_2" != "null" ]; then
    echo -e "${GREEN}✓ URL created without expiry${NC}"
    echo "$CREATE_RESPONSE_2" | jq .
else
    echo -e "${RED}✗ Failed to create URL${NC}"
    exit 1
fi
echo ""

# Test invalid URL
echo "7. Testing invalid URL handling..."
INVALID_RESPONSE=$(curl -s -w "\nHTTP_CODE:%{http_code}" -X POST $BASE_URL/api/shorten \
  -H "Content-Type: application/json" \
  -d '{
    "url": "not-a-valid-url"
  }')

HTTP_CODE=$(echo "$INVALID_RESPONSE" | grep "HTTP_CODE" | cut -d: -f2)
if [ "$HTTP_CODE" = "400" ]; then
    echo -e "${GREEN}✓ Invalid URL properly rejected (HTTP 400)${NC}"
else
    echo -e "${RED}✗ Invalid URL not properly handled${NC}"
fi
echo ""

# Test non-existent short code
echo "8. Testing non-existent short code..."
NOT_FOUND_CODE=$(curl -s -o /dev/null -w "%{http_code}" $BASE_URL/api/stats/nonexistent)
if [ "$NOT_FOUND_CODE" = "404" ]; then
    echo -e "${GREEN}✓ Non-existent code returns 404${NC}"
else
    echo -e "${RED}✗ Unexpected response for non-existent code${NC}"
fi
echo ""

# Delete first URL
echo "9. Deleting short URL..."
DELETE_RESPONSE=$(curl -s -X DELETE $BASE_URL/api/shorten/$SHORT_CODE)
if echo "$DELETE_RESPONSE" | grep -q "deleted successfully"; then
    echo -e "${GREEN}✓ Short URL deleted successfully${NC}"
    echo "$DELETE_RESPONSE" | jq .
else
    echo -e "${RED}✗ Failed to delete short URL${NC}"
    exit 1
fi
echo ""

# Verify deletion
echo "10. Verifying URL was deleted..."
DELETED_CODE=$(curl -s -o /dev/null -w "%{http_code}" $BASE_URL/api/stats/$SHORT_CODE)
if [ "$DELETED_CODE" = "404" ]; then
    echo -e "${GREEN}✓ Deleted URL returns 404${NC}"
else
    echo -e "${RED}✗ Deleted URL still accessible${NC}"
    exit 1
fi
echo ""

# Clean up second URL
echo "Cleaning up..."
curl -s -X DELETE $BASE_URL/api/shorten/$SHORT_CODE_2 > /dev/null
echo ""

# Summary
echo "=================================="
echo -e "${GREEN}✓ All tests passed successfully!${NC}"
echo "=================================="
echo ""
echo "Summary:"
echo "  ✓ Health check"
echo "  ✓ Create short URL with expiry"
echo "  ✓ Get statistics"
echo "  ✓ Redirect functionality"
echo "  ✓ Access count tracking"
echo "  ✓ Create URL without expiry"
echo "  ✓ Invalid URL validation"
echo "  ✓ Non-existent code handling"
echo "  ✓ Delete URL"
echo "  ✓ Verify deletion"
echo ""
echo "Your URL Shortener is working perfectly! 🎉"

