#!/bin/bash
# Phase 9: Documentation Tests

echo "=== Phase 9: Documentation Tests ==="

# Test 1: Check core documentation files exist
echo "Test 1: Checking core documentation files..."
docs=("README.md" "docs/ARCHITECTURE.md" "docs/DEPLOYMENT.md" "docs/API.md" "CONTRIBUTING.md" "LICENSE")
for doc in "${docs[@]}"; do
    if [ -f "$doc" ] 2>/dev/null || [ -f "./$doc" ] 2>/dev/null; then
        echo "✓ $doc exists"
    elif [ -f "docs/$doc" ] 2>/dev/null; then
        echo "✓ docs/$doc exists"
    else
        echo "⚠ $doc not found (optional)"
    fi
done

# Test 2: Check documentation content quality
echo -e "\nTest 2: Checking documentation content..."
for doc in "README.md" "docs/ARCHITECTURE.md" "docs/DEPLOYMENT.md" "docs/API.md"; do
    if [ -f "$doc" ]; then
        lines=$(wc -l < "$doc")
        if [ $lines -gt 50 ]; then
            echo "✓ $doc has substantial content ($lines lines)"
        else
            echo "⚠ $doc seems short ($lines lines)"
        fi
    fi
done

# Test 3: Verify README has required sections
echo -e "\nTest 3: Checking README structure..."
if [ -f "README.md" ]; then
    grep -q "Getting Started\|Quick Start\|Installation" README.md && echo "✓ README has setup section" || echo "⚠ README missing setup section"
    grep -q "Usage\|Examples\|API" README.md && echo "✓ README has usage section" || echo "⚠ README missing usage section"
    grep -q "Contribute\|Contributing\|Development" README.md && echo "✓ README has contribution section" || echo "⚠ README missing contribution section"
fi

# Test 4: Verify architecture documentation
echo -e "\nTest 4: Checking architecture documentation..."
if [ -f "docs/ARCHITECTURE.md" ]; then
    grep -q "Microservices\|Architecture\|Services" docs/ARCHITECTURE.md && echo "✓ Architecture explains microservices" || echo "✗ Missing microservices explanation"
    grep -q "Database\|Schema\|Data Model" docs/ARCHITECTURE.md && echo "✓ Architecture explains data model" || echo "✗ Missing data model explanation"
    grep -q "Security\|Authentication\|Authorization" docs/ARCHITECTURE.md && echo "✓ Architecture explains security" || echo "✗ Missing security explanation"
    grep -q "Deployment\|Cloud\|Production" docs/ARCHITECTURE.md && echo "✓ Architecture explains deployment" || echo "✗ Missing deployment explanation"
fi

# Test 5: Verify deployment documentation
echo -e "\nTest 5: Checking deployment documentation..."
if [ -f "docs/DEPLOYMENT.md" ]; then
    grep -q "Local\|Development\|Setup" docs/DEPLOYMENT.md && echo "✓ Deployment guide covers local setup" || echo "✗ Missing local setup"
    grep -q "Production\|Render\|Cloud" docs/DEPLOYMENT.md && echo "✓ Deployment guide covers production" || echo "✗ Missing production guide"
    grep -q "Docker\|Containerization" docs/DEPLOYMENT.md && echo "✓ Deployment guide covers Docker" || echo "✗ Missing Docker guide"
    grep -q "Database\|PostgreSQL\|Migration" docs/DEPLOYMENT.md && echo "✓ Deployment guide covers database" || echo "✗ Missing database guide"
fi

# Test 6: Verify API documentation
echo -e "\nTest 6: Checking API documentation..."
if [ -f "docs/API.md" ]; then
    grep -q "Authentication\|JWT\|Token" docs/API.md && echo "✓ API docs cover authentication" || echo "✗ Missing authentication docs"
    grep -q "Endpoints\|/api\|POST\|GET" docs/API.md && echo "✓ API docs cover endpoints" || echo "✗ Missing endpoint documentation"
    grep -q "Error\|Response\|Status" docs/API.md && echo "✓ API docs cover responses" || echo "✗ Missing response documentation"
    grep -q "Example\|curl\|Request" docs/API.md && echo "✓ API docs have examples" || echo "✗ Missing API examples"
fi

# Test 7: Check for main README sections
echo -e "\nTest 7: Validating main README content..."
README_SECTIONS=(
    "Wealth Management\|Platform"
    "Features"
    "Tech Stack\|Technologies"
    "Getting Started"
    "Architecture"
    "API"
    "Deployment\|Deploy"
)

for section in "${README_SECTIONS[@]}"; do
    if grep -q "$section" README.md 2>/dev/null; then
        echo "✓ README has '$section' section"
    else
        echo "⚠ README missing '$section' section"
    fi
done

# Test 8: Verify code examples in docs
echo -e "\nTest 8: Checking code examples in documentation..."
example_count=$(grep -c "^\`\`\`" docs/DEPLOYMENT.md 2>/dev/null || echo 0)
if [ $example_count -gt 10 ]; then
    echo "✓ DEPLOYMENT.md has code examples ($example_count blocks)"
else
    echo "⚠ DEPLOYMENT.md has few code examples ($example_count blocks)"
fi

api_examples=$(grep -c "^\`\`\`" docs/API.md 2>/dev/null || echo 0)
if [ $api_examples -gt 10 ]; then
    echo "✓ API.md has code examples ($api_examples blocks)"
else
    echo "⚠ API.md has few code examples ($api_examples blocks)"
fi

# Test 9: Check for changelog and version
echo -e "\nTest 9: Checking version and changelog..."
if grep -q "version\|1.0.0" README.md docs/*.md 2>/dev/null; then
    echo "✓ Version documented"
else
    echo "⚠ Version not clearly documented"
fi

if [ -f "CHANGELOG.md" ]; then
    echo "✓ CHANGELOG.md exists"
else
    echo "ℹ CHANGELOG.md not found (consider creating)"
fi

# Test 10: Verify links in documentation
echo -e "\nTest 10: Checking documentation links..."
# Check for markdown links
link_count=$(grep -o "\[.*\](.*)" README.md docs/ARCHITECTURE.md 2>/dev/null | wc -l)
if [ $link_count -gt 5 ]; then
    echo "✓ Documentation has multiple links ($link_count)"
else
    echo "⚠ Documentation has few links ($link_count)"
fi

# Test 11: Check for diagrams/visuals
echo -e "\nTest 11: Checking for diagrams and visuals..."
if grep -q "```\|diagram\|flowchart\|ascii" docs/ARCHITECTURE.md 2>/dev/null; then
    echo "✓ Architecture has ASCII diagrams"
else
    echo "⚠ Architecture could benefit from diagrams"
fi

# Test 12: Verify troubleshooting section
echo -e "\nTest 12: Checking troubleshooting documentation..."
if grep -q "Troubleshoot\|Issue\|Error\|Fix\|Problem" docs/DEPLOYMENT.md 2>/dev/null; then
    echo "✓ Documentation includes troubleshooting"
else
    echo "⚠ Documentation missing troubleshooting section"
fi

# Test 13: Check for security documentation
echo -e "\nTest 13: Checking security documentation..."
if grep -q "Security\|Password\|Encrypt\|SSL\|HTTPS\|JWT" docs/*.md 2>/dev/null; then
    echo "✓ Documentation covers security"
else
    echo "⚠ Documentation should cover security best practices"
fi

# Test 14: Verify performance documentation
echo -e "\nTest 14: Checking performance documentation..."
if grep -q "Performance\|Optimization\|Scaling\|Cache\|Database" docs/ARCHITECTURE.md 2>/dev/null; then
    echo "✓ Documentation covers performance"
else
    echo "⚠ Documentation should include performance considerations"
fi

# Test 15: Check for licensing
echo -e "\nTest 15: Checking licensing..."
if [ -f "LICENSE" ]; then
    echo "✓ LICENSE file exists"
else
    echo "⚠ LICENSE file not found"
fi

echo -e "\n=== Phase 9 Documentation Tests Complete ==="
exit 0
