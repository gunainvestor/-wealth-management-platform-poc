# Team Collaboration & Access Guide

## Overview

This guide helps you set up team member access, configure GitHub permissions, and establish collaboration workflows for the Wealth Management Platform development.

## GitHub Repository Access

### Step 1: Add Team Members to GitHub

**For Organization/Enterprise**:

1. Go to GitHub Repository → Settings → Collaborators & teams
2. Click "Add people" or "Add teams"
3. Search for team member username
4. Select permission level:
   - **Pull**: Read-only access (viewers)
   - **Push**: Write access (developers)
   - **Admin**: Full access (maintainers)

**Recommended Structure**:

```
Repository: wealth-management-platform-poc

├── Admins (Full Access)
│   ├── Project Lead
│   └── Tech Lead
│
├── Maintainers (Write + Review)
│   ├── Backend Team Lead
│   ├── Frontend Team Lead
│   └── DevOps Lead
│
├── Developers (Write)
│   ├── Backend Engineers
│   ├── Frontend Engineers
│   └── QA Engineers
│
└── Stakeholders (Read-only)
    ├── Product Manager
    ├── Business Analysts
    └── Investors
```

### Step 2: Configure Branch Protection Rules

1. Go to Settings → Branches → Branch protection rules
2. Click "Add rule" for `main` branch
3. Enable:
   - ✅ Require pull request reviews before merging (2 approvals)
   - ✅ Require status checks to pass before merging
   - ✅ Require branches to be up to date
   - ✅ Require code reviews before merging
   - ✅ Dismiss stale pull request approvals

```yaml
# .github/branch-protection.json
{
  "branches": [
    {
      "name": "main",
      "protection": {
        "required_pull_request_reviews": {
          "required_approving_review_count": 2,
          "require_code_owner_reviews": true,
          "dismiss_stale_reviews": true
        },
        "required_status_checks": {
          "strict": true,
          "contexts": [
            "backend",
            "frontend",
            "security",
            "integration-tests"
          ]
        }
      }
    }
  ]
}
```

## Development Workflow

### Feature Branch Workflow

1. **Create Feature Branch**:
   ```bash
   git checkout main
   git pull origin main
   git checkout -b feature/descriptive-name
   
   # Examples:
   # feature/portfolio-analytics
   # feature/admin-dashboard
   # bug/jwt-token-expiration
   # refactor/database-queries
   ```

2. **Make Changes**:
   ```bash
   # Make code changes locally
   npm run lint      # Frontend
   mvn clean verify  # Backend
   
   # Test locally
   npm run test
   mvn test
   ```

3. **Commit with Good Messages**:
   ```bash
   git add .
   git commit -m "feat: add portfolio analytics dashboard
   
   - Implemented performance metrics calculation
   - Added Recharts visualization component
   - Integrated with portfolio service API
   - Added unit tests (95% coverage)
   
   Fixes #42"
   ```

4. **Push to GitHub**:
   ```bash
   git push origin feature/descriptive-name
   ```

5. **Open Pull Request**:
   - Go to GitHub → Pull Requests → New PR
   - Select base: `main`, compare: your branch
   - Fill title and description
   - Request reviewers (minimum 2 approvals)
   - Wait for CI/CD checks to pass

6. **Address Review Comments**:
   ```bash
   # Make requested changes
   git add .
   git commit -m "review: address feedback from PR #123"
   git push origin feature/descriptive-name
   ```

7. **Merge to Main**:
   ```bash
   # After approvals and checks pass
   # Click "Squash and merge" in GitHub
   # or merge with merge commit if conventional
   ```

### Branch Naming Convention

```
[type]/[scope]/[description]

Types: feature, bug, refactor, docs, test, chore
Scopes: backend, frontend, infra, docs, ci
Description: lowercase, hyphens, descriptive

Examples:
✅ feature/backend/jwt-validation
✅ bug/frontend/login-button-styling
✅ refactor/database/connection-pooling
❌ Feature/My-Changes
❌ f1
```

### Commit Message Convention

```
[type]([scope]): [subject]

[body]

[footer]

Types: feat, fix, docs, style, refactor, test, chore
Scope: backend, frontend, infra, ci, docs
Subject: lowercase, imperative, ~50 chars
Body: detailed explanation, wrap at 72 chars
Footer: Closes #123

Example:
feat(backend): implement portfolio rebalancing

Add automatic portfolio rebalancing logic that:
- Calculates deviation from target allocation
- Generates rebalancing recommendations
- Executes trades if within threshold

Closes #156
```

## Team Roles & Responsibilities

### Backend Team

**Lead**: Backend Team Lead
**Members**: 2-3 Backend Engineers

**Responsibilities**:
- ✅ Maintain microservices architecture
- ✅ API design and implementation
- ✅ Database optimization
- ✅ Performance testing
- ✅ Integration tests

**Code Review Guidelines**:
- Check API contract compatibility
- Verify database query efficiency
- Ensure security best practices
- Validate error handling

**Deployments**:
- Staging: On PR approval
- Production: On main merge (auto via Render)

### Frontend Team

**Lead**: Frontend Team Lead
**Members**: 2-3 Frontend Engineers

**Responsibilities**:
- ✅ UI/UX implementation
- ✅ React component development
- ✅ Client-side state management
- ✅ Responsive design
- ✅ E2E testing

**Code Review Guidelines**:
- Check component reusability
- Verify TypeScript types
- Ensure accessibility (A11y)
- Validate responsive behavior

**Deployments**:
- Staging: On PR approval
- Production: On main merge (auto via Render)

### DevOps Team

**Lead**: DevOps Lead
**Members**: 1-2 DevOps Engineers

**Responsibilities**:
- ✅ CI/CD pipeline maintenance
- ✅ Infrastructure management (Render/AWS)
- ✅ Database administration
- ✅ Monitoring and alerting
- ✅ Security compliance

**Code Review Guidelines**:
- Check GitHub Actions workflows
- Verify deployment configurations
- Ensure security hardening
- Validate scalability approach

### QA Team

**Lead**: QA Lead (if present)
**Members**: 1-2 QA Engineers

**Responsibilities**:
- ✅ Test planning and strategy
- ✅ Manual testing
- ✅ Test automation
- ✅ Bug reporting and tracking
- ✅ Performance testing

**Code Review Guidelines**:
- Check test coverage
- Verify test quality
- Validate testing approach
- Ensure edge cases covered

## Communication Tools

### Recommended Stack

| Tool | Purpose | Frequency |
|------|---------|-----------|
| **GitHub Issues** | Bug tracking, task management | Daily |
| **GitHub Discussions** | Architecture, design decisions | Weekly |
| **Pull Request Comments** | Code review, inline feedback | Per PR |
| **Email** | Important updates, stakeholder reports | Weekly |
| **Slack** (optional) | Quick questions, updates | As needed |

### Weekly Sync Schedule

```
Monday 10:00 AM: Full Team Standup (15 min)
  - Progress update from each team
  - Blockers and risks
  - Week priorities

Wednesday 2:00 PM: Backend Team Sync (30 min)
  - API design reviews
  - Performance discussion
  - Infrastructure updates

Thursday 2:00 PM: Frontend Team Sync (30 min)
  - UI/UX feedback
  - Component architecture
  - Testing strategy

Friday 4:00 PM: Release Planning (30 min)
  - Code review status
  - Deployment readiness
  - Next week planning
```

## Access Management

### GitHub Personal Access Tokens

**Create Token for Local Development**:

1. GitHub Settings → Developer settings → Personal access tokens
2. Click "Generate new token"
3. Select scopes:
   - ✅ `repo` (full control of private repositories)
   - ✅ `read:user` (read user profile data)
   - ✅ `workflow` (update GitHub Action workflows)

4. Copy token and save securely
5. Use as password when cloning via HTTPS:

```bash
git clone https://github_username:token@github.com/org/repo.git
```

**Or Configure in Git**:

```bash
# Store credentials in macOS Keychain
git config --global credential.helper osxkeychain

# First HTTPS clone will prompt for credentials
git clone https://github.com/org/repo.git
# Enter username and token when prompted
```

### SSH Keys (Recommended)

1. **Generate SSH Key**:
   ```bash
   ssh-keygen -t ed25519 -C "your-email@example.com"
   # Press Enter for default location
   # Enter passphrase (optional but recommended)
   ```

2. **Add to SSH Agent**:
   ```bash
   ssh-add ~/.ssh/id_ed25519
   ```

3. **Add to GitHub**:
   ```bash
   # Copy public key
   cat ~/.ssh/id_ed25519.pub | pbcopy
   
   # GitHub Settings → SSH and GPG keys → New SSH key
   # Paste key and save
   ```

4. **Clone via SSH**:
   ```bash
   git clone git@github.com:org/repo.git
   ```

## Documentation Standards

All documentation should follow this structure:

```markdown
# Feature/Component Name

## Overview
Brief description of what this is

## Prerequisites
What's needed before using this

## Quick Start
Step-by-step getting started (5 min)

## Detailed Guide
In-depth explanation with examples

## Troubleshooting
Common issues and solutions

## References
Links to related resources
```

### Update Documentation When:

- [ ] Creating new API endpoints
- [ ] Changing database schema
- [ ] Modifying deployment process
- [ ] Adding new dependencies
- [ ] Changing configuration options
- [ ] Adding team members
- [ ] Setting up new tools/services

## Code Review Process

### For Pull Request Authors

1. **Self-Review First**:
   ```bash
   git diff main...HEAD
   # Review your own changes
   # Ensure tests pass
   # Check formatting/linting
   ```

2. **Write Good PR Description**:
   ```markdown
   ## What
   Description of changes
   
   ## Why
   Why this change is needed
   
   ## How
   Implementation details
   
   ## Testing
   How to test these changes
   
   ## Checklist
   - [ ] Tests added
   - [ ] Documentation updated
   - [ ] No breaking changes
   - [ ] Ready for review
   ```

3. **Request Reviewers**:
   - Request team lead first
   - Request 1-2 peer developers
   - Wait for minimum 2 approvals

### For Code Reviewers

**Review Checklist**:
- [ ] Code follows style guide
- [ ] Tests are adequate (>80% coverage)
- [ ] No obvious bugs or performance issues
- [ ] Documentation updated
- [ ] Backward compatible (or breaking change noted)
- [ ] Security best practices followed
- [ ] Ready for production

**Approval Comment Template**:
```
Looks good! A few notes:

1. Consider caching this query (perf)
2. Add error handling for null case
3. Update API docs with new endpoint

Approving as is - address in future PR.
```

## Onboarding Checklist

New team member onboarding:

- [ ] GitHub account created
- [ ] Added to repository with appropriate permissions
- [ ] SSH/HTTPS access configured
- [ ] Local development environment set up
  - [ ] Java 17 + Maven installed
  - [ ] Node.js 18+ + npm installed
  - [ ] PostgreSQL client tools installed
  - [ ] Docker installed (optional)
- [ ] Repository cloned locally
- [ ] Backend builds successfully: `mvn clean package`
- [ ] Frontend builds successfully: `npm run build`
- [ ] Tests run successfully
- [ ] Documentation read (README, CONTRIBUTING, API docs)
- [ ] First PR submitted (even small fix/doc update)
- [ ] Assigned to 1-2 team leads as mentors
- [ ] Added to Slack/communication channels

## Release Process

### Version Numbering: Semantic Versioning

```
MAJOR.MINOR.PATCH-PRERELEASE+BUILD

MAJOR: Breaking changes
MINOR: New features (backward compatible)
PATCH: Bug fixes

Examples:
1.0.0      - Initial release
1.1.0      - Add portfolio analytics feature
1.1.1      - Fix portfolio calculation bug
2.0.0-rc1  - Release candidate for v2
```

### Release Steps

1. **Create Release Branch**:
   ```bash
   git checkout -b release/v1.1.0
   ```

2. **Update Versions**:
   - `backend/pom.xml`: Update version
   - `frontend/package.json`: Update version
   - `CHANGELOG.md`: Add release notes

3. **Create Release PR**:
   ```bash
   git push origin release/v1.1.0
   # Create PR to main on GitHub
   # Title: "Release: v1.1.0"
   ```

4. **Merge & Tag**:
   ```bash
   # After PR merged to main
   git tag -a v1.1.0 -m "Release version 1.1.0"
   git push origin v1.1.0
   ```

5. **Deploy**:
   - CI/CD automatically deploys main → Render
   - Monitor deployment logs
   - Verify in production

## Security Best Practices

### For All Team Members

- ✅ **Never commit secrets**: API keys, passwords, tokens
- ✅ **Use environment variables**: Store sensitive data outside code
- ✅ **Review before pushing**: Check for accidental secrets
- ✅ **Use branch protection**: Prevent direct pushes to main
- ✅ **Require code reviews**: Always use PR workflow
- ✅ **Keep dependencies updated**: Run security scans regularly
- ✅ **Use HTTPS/SSH**: Encrypt network communication
- ✅ **Rotate access tokens**: Change tokens periodically

### Secret Management

```bash
# DO NOT COMMIT SECRETS
❌ git add .env             # Contains secrets
❌ git add config.properties  # Contains passwords

# DO COMMIT:
✅ git add .env.example    # Template with placeholders
✅ git add .env.development # Dev secrets (safe values)

# LOCAL SETUP:
cp .env.example .env       # Copy template
# Edit .env with your actual values (not committed)
```

## Metrics & Performance

### Track These Metrics

| Metric | Target | Tool |
|--------|--------|------|
| PR Review Time | <24h | GitHub |
| Build Time | <5min | GitHub Actions |
| Test Coverage | >80% | Codecov |
| Deployment Frequency | Daily | Render |
| Mean Time to Recovery | <1h | Monitoring |

### Track in This File

```
docs/TEAM_METRICS.md
```

## Support & Escalation

### Decision Matrix

| Issue Type | Owner | Escalate To |
|-----------|-------|------------|
| Code style | Developer | Team Lead |
| Architecture | Tech Lead | CTO |
| Deadline risk | Manager | Director |
| Security issue | DevOps Lead | CTO + Legal |
| Budget overrun | Manager | Finance |

---

**Quick Links**:
- [README.md](../README.md) - Project overview
- [CONTRIBUTING.md](../CONTRIBUTING.md) - Development guide
- [API.md](./API.md) - API documentation
- [ARCHITECTURE.md](./ARCHITECTURE.md) - System design

**Last Updated**: 2026-07-26
**Version**: 1.0
