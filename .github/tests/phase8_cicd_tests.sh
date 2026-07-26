#!/bin/bash
# Phase 8: CI/CD Pipeline Integration Tests

echo "=== Phase 8: CI/CD Pipeline Tests ==="

# Test 1: Verify GitHub Actions Workflows exist
echo "Test 1: Checking GitHub Actions workflows..."
workflows=("backend.yml" "frontend.yml" "deploy.yml" "integration-tests.yml" "security.yml")
for workflow in "${workflows[@]}"; do
    if [ -f ".github/workflows/$workflow" ]; then
        echo "✓ $workflow exists"
    else
        echo "✗ $workflow missing"
        exit 1
    fi
done

# Test 2: Verify workflow syntax (GitHub Actions validate)
echo -e "\nTest 2: Verifying workflow files..."
for workflow in "${workflows[@]}"; do
    if grep -q "name:" ".github/workflows/$workflow"; then
        echo "✓ $workflow has name defined"
    else
        echo "✗ $workflow missing name"
        exit 1
    fi
done

# Test 3: Verify trigger events
echo -e "\nTest 3: Checking workflow triggers..."
grep -q "on:" ".github/workflows/backend.yml" && echo "✓ Backend workflow has triggers" || exit 1
grep -q "on:" ".github/workflows/frontend.yml" && echo "✓ Frontend workflow has triggers" || exit 1
grep -q "on:" ".github/workflows/deploy.yml" && echo "✓ Deploy workflow has triggers" || exit 1

# Test 4: Verify backend workflow jobs
echo -e "\nTest 4: Verifying backend workflow jobs..."
grep -q "build-and-test:" ".github/workflows/backend.yml" && echo "✓ Backend has build-and-test job" || exit 1
grep -q "maven" ".github/workflows/backend.yml" && echo "✓ Backend uses Maven" || exit 1
grep -q "java-version: '17'" ".github/workflows/backend.yml" && echo "✓ Backend targets Java 17" || exit 1

# Test 5: Verify frontend workflow jobs
echo -e "\nTest 5: Verifying frontend workflow jobs..."
grep -q "build-and-test:" ".github/workflows/frontend.yml" && echo "✓ Frontend has build-and-test job" || exit 1
grep -q "node-version: '18'" ".github/workflows/frontend.yml" && echo "✓ Frontend uses Node 18" || exit 1
grep -q "npm ci" ".github/workflows/frontend.yml" && echo "✓ Frontend installs dependencies" || exit 1

# Test 6: Verify Docker image building
echo -e "\nTest 6: Verifying Docker image building..."
grep -q "Build Docker Image" ".github/workflows/backend.yml" && echo "✓ Backend builds Docker image" || exit 1
grep -q "Build Docker Image" ".github/workflows/frontend.yml" && echo "✓ Frontend builds Docker image" || exit 1

# Test 7: Verify Render deployment
echo -e "\nTest 7: Verifying Render deployment..."
grep -q "RENDER_DEPLOY_HOOK" ".github/workflows/deploy.yml" && echo "✓ Deploy workflow uses Render hooks" || exit 1

# Test 8: Verify security scanning
echo -e "\nTest 8: Verifying security scanning..."
grep -q "trivy" ".github/workflows/security.yml" && echo "✓ Security workflow uses Trivy" || exit 1
grep -q "dependency-check" ".github/workflows/security.yml" && echo "✓ Security workflow checks dependencies" || exit 1

# Test 9: Verify test artifact uploads
echo -e "\nTest 9: Verifying test artifact uploads..."
grep -q "upload-artifact" ".github/workflows/backend.yml" && echo "✓ Backend uploads test results" || exit 1
grep -q "upload-artifact" ".github/workflows/integration-tests.yml" && echo "✓ Integration tests upload results" || exit 1

# Test 10: Verify branch protection
echo -e "\nTest 10: Checking branch configurations..."
grep -q "main" ".github/workflows/deploy.yml" && echo "✓ Deploy triggers on main branch" || exit 1

echo -e "\n=== All Phase 8 CI/CD tests passed! ==="
exit 0
