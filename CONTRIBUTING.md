# Contributing to Wealth Management Platform

## Getting Started

### Prerequisites

- JDK 17 or later
- Node.js 18+
- Maven 3.9+
- Docker & Docker Compose
- Git

### Development Setup

1. **Clone the repository**:
   ```bash
   git clone https://github.com/yourusername/wealth-mgmnt-poc.git
   cd wealth-mgmnt-poc
   ```

2. **Start development environment**:
   ```bash
   docker-compose up -d
   cd backend
   mvn clean install
   cd ../frontend
   npm install
   npm run dev
   ```

3. **Access the application**:
   - Frontend: http://localhost:3000
   - API: http://localhost:8080

## Development Workflow

### Creating a Feature

1. **Create a feature branch**:
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. **Make your changes**:
   - Follow the code style guidelines below
   - Add tests for new functionality
   - Update documentation as needed

3. **Test your changes**:
   ```bash
   # Backend tests
   cd backend
   mvn clean test

   # Frontend tests
   cd frontend
   npm test
   ```

4. **Commit your changes**:
   ```bash
   git commit -m "feat: Add your feature description

   - Detailed explanation of changes
   - Any breaking changes noted
   - Closes #issue-number"
   ```

5. **Push and create Pull Request**:
   ```bash
   git push origin feature/your-feature-name
   ```

## Code Style Guidelines

### Java Backend

- **Formatting**: Google Java Style with 4-space indentation
- **Naming**:
  - Classes: `PascalCase` (e.g., `PortfolioService`)
  - Methods: `camelCase` (e.g., `getPortfolioById`)
  - Constants: `UPPER_SNAKE_CASE`
  - Private fields: prefix with underscore (optional)

- **Annotations**:
  - Use Lombok: `@Slf4j`, `@RequiredArgsConstructor`, `@Builder`
  - Proper Spring annotations: `@Service`, `@Repository`, `@Component`
  - JPA annotations: `@Entity`, `@OneToMany`, `@ManyToOne`

- **Error Handling**:
  - Create specific exceptions for different error scenarios
  - Include meaningful error messages
  - Use proper HTTP status codes

Example:
```java
@Service
@RequiredArgsConstructor
@Slf4j
public class PortfolioService {
    private final PortfolioRepository portfolioRepository;
    
    public Portfolio getPortfolioById(Long id) {
        log.debug("Fetching portfolio with ID: {}", id);
        return portfolioRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Portfolio not found"));
    }
}
```

### TypeScript/React Frontend

- **Formatting**: Prettier (4 spaces, single quotes)
- **Naming**:
  - Components: `PascalCase` (e.g., `PortfolioCard.tsx`)
  - Hooks: `useCamelCase` (e.g., `usePortfolios`)
  - Files: Match component name
  - Constants: `UPPER_SNAKE_CASE`

- **Component Structure**:
  - Functional components only
  - TypeScript interfaces for props
  - Custom hooks for logic
  - Tailwind CSS for styling

Example:
```tsx
interface PortfolioCardProps {
  portfolio: Portfolio;
  onEdit: (id: number) => void;
}

const PortfolioCard: React.FC<PortfolioCardProps> = ({ portfolio, onEdit }) => {
  return (
    <div className="card">
      <h3>{portfolio.name}</h3>
      <button onClick={() => onEdit(portfolio.id)}>Edit</button>
    </div>
  );
};

export default PortfolioCard;
```

## Testing Requirements

### Backend Tests

- **Unit Tests**: Minimum 70% code coverage
- **Integration Tests**: For API endpoints
- **Test Framework**: JUnit 5, Mockito
- **Naming**: `MethodNameTest` or `MethodNameShould`

Example:
```java
@Test
public void createPortfolio_ShouldReturnPortfolioWithGeneratedId() {
    PortfolioDTO dto = new PortfolioDTO(/* ... */);
    Portfolio created = portfolioService.createPortfolio(dto);
    assertThat(created.getId()).isNotNull();
}
```

### Frontend Tests

- **Unit Tests**: For utilities and hooks
- **Component Tests**: Vitest or Jest
- **E2E Tests**: Playwright for critical flows
- **Coverage**: Minimum 60%

Example:
```tsx
import { render, screen } from '@testing-library/react';
import Dashboard from '@/pages/Dashboard';

describe('Dashboard', () => {
  it('displays portfolio value', () => {
    render(<Dashboard />);
    expect(screen.getByText(/Total Portfolio Value/i)).toBeInTheDocument();
  });
});
```

## Pull Request Process

1. **PR Title Format**: `[Type]: Brief description`
   - Types: `feat`, `fix`, `docs`, `test`, `refactor`, `chore`
   - Example: `[feat]: Add portfolio rebalancing alerts`

2. **PR Description**:
   ```markdown
   ## Description
   Brief explanation of the changes

   ## Type of Change
   - [ ] New feature
   - [ ] Bug fix
   - [ ] Breaking change
   - [ ] Documentation update

   ## Testing
   - [ ] Unit tests added
   - [ ] Integration tests added
   - [ ] Manual testing completed

   ## Checklist
   - [ ] Code follows style guidelines
   - [ ] Tests passing
   - [ ] Documentation updated
   - [ ] No breaking changes (or documented)
   ```

3. **Review Requirements**:
   - Minimum 2 approvals required
   - All CI checks must pass
   - No merge conflicts
   - Code review feedback addressed

## Commit Message Guidelines

Follow Conventional Commits format:

```
<type>(<scope>): <subject>

<body>

<footer>
```

- **Type**: `feat`, `fix`, `docs`, `test`, `chore`, `refactor`
- **Scope**: Service or module affected (e.g., `portfolio-service`)
- **Subject**: Imperative, lowercase, no period
- **Body**: Explain what and why (if complex)
- **Footer**: Reference issues or breaking changes

Examples:
```
feat(portfolio): Add drift detection for rebalancing alerts

fix(advisor): Correct AUM aggregation calculation

docs(api): Update endpoint documentation with examples
```

## Documentation

### Code Comments

- Comment public methods and complex logic
- Use JavaDoc/TSDoc format
- Explain "why" not "what"

```java
/**
 * Calculate portfolio drift percentage for asset class.
 * Drift is defined as the absolute difference between 
 * target and current allocation percentages.
 * 
 * @param targetAllocation Target allocation percentage
 * @param currentAllocation Current allocation percentage
 * @return Drift percentage (e.g., 0.05 for 5%)
 */
public BigDecimal calculateDrift(BigDecimal target, BigDecimal current) {
    return target.subtract(current).abs();
}
```

### API Documentation

- Use OpenAPI/Swagger annotations
- Document request/response models
- Include error responses
- Add usage examples

## Performance Guidelines

- **Database**: Use indexes for frequently queried fields
- **Caching**: Cache expensive operations (30min+ TTL)
- **API**: Response time target <500ms
- **Frontend**: Bundle size <200KB gzipped

## Security Guidelines

- **Dependencies**: Keep up to date, use dependabot
- **Secrets**: Never commit credentials
- **Authentication**: Always verify JWT tokens
- **SQL**: Use parameterized queries (prevent injection)
- **Validation**: Validate all user input

## Issue Reporting

When reporting issues, include:

1. **Description**: Clear explanation of problem
2. **Steps to Reproduce**: Exact reproduction steps
3. **Expected Behavior**: What should happen
4. **Actual Behavior**: What actually happened
5. **Environment**:
   - OS version
   - Java/Node version
   - Browser (for frontend)
6. **Logs**: Error messages and stack traces
7. **Screenshots**: Visual bugs

## Release Process

1. Update version numbers in `pom.xml` and `package.json`
2. Update `CHANGELOG.md` with all changes
3. Create release branch: `release/v1.0.0`
4. Tag release: `git tag -a v1.0.0 -m "Version 1.0.0"`
5. Push branch and tag
6. Create GitHub Release with changelog
7. Deploy to production

## Questions or Need Help?

- **GitHub Issues**: Report bugs and suggest features
- **Discussions**: Ask questions and share ideas
- **Email**: dev@wealth-mgmt.com

Thank you for contributing to Wealth Management Platform!
