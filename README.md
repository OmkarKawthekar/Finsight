# Personal Finance Tracker

A comprehensive web application for personal finance management with automated expense categorization, banking API integration, and interactive dashboards. This application provides a complete solution for tracking income, expenses, budgets, savings goals, and bank accounts with a modern, responsive web interface.

## 🚀 Features Implemented

### ✅ Core Features
- **User Management**: Demo user system with role-based access
- **Transaction Management**: Add, edit, delete, and categorize financial transactions
- **Automated Categorization**: ML-based transaction categorization using pattern matching
- **Budget Management**: Monthly budget setting and tracking by category
- **Savings Goals**: Goal setting with progress tracking and visual indicators
- **Bank Account Integration**: Connect and manage multiple bank accounts
- **Interactive Dashboard**: Real-time financial overview with charts and metrics
- **CSV Import**: Upload transaction data from CSV files

### ✅ Advanced Features
- **Real-time Budget Tracking**: Visual indicators for budget status (under, near limit, over budget)
- **Smart Categorization**: Merchant-specific and keyword-based categorization with confidence scoring
- **Spending Analytics**: Category breakdown, monthly trends, and spending patterns
- **Goal Progress Tracking**: Visual progress bars with overdue notifications
- **Bank Account Sync**: Mock banking API integration for transaction synchronization
- **Responsive Design**: Modern UI built with Bootstrap 5 and Chart.js

### ✅ Technical Features
- **RESTful API**: Complete backend API for all operations
- **Database Integration**: MySQL database with JPA/Hibernate
- **Security Ready**: Spring Security integration (ready for authentication)
- **Data Validation**: Input validation and error handling
- **Sample Data**: Automatic initialization with realistic sample data

## 🛠️ Technology Stack

- **Backend**: Spring Boot 3.5.4, Java 17
- **Database**: MySQL 8.0
- **Frontend**: Thymeleaf, Bootstrap 5, Chart.js, Font Awesome
- **Security**: Spring Security (configured)
- **APIs**: RESTful APIs with JSON
- **Build Tool**: Maven
- **Charts**: Chart.js for interactive visualizations

## 📋 Prerequisites

- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher
- Modern web browser (Chrome, Firefox, Safari, Edge)

## 🚀 Quick Start

### 1. Clone and Setup
```bash
git clone <repository-url>
cd finance
```

### 2. Database Configuration
Update `src/main/resources/application.properties` with your MySQL credentials:
```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 3. Build and Run
```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

### 4. Access the Application
Open your browser and navigate to:
```
http://localhost:8080
```

**Demo Credentials:**
- Username: `demo`
- Password: `demo123`

## 📱 Application Features

### 🏠 Dashboard (`/dashboard`)
- **Financial Overview**: Total income, expenses, net savings, and savings rate
- **Category Breakdown**: Pie chart showing expense distribution
- **Recent Transactions**: Latest 10 transactions with details
- **Savings Goals**: Progress bars for all active goals
- **Budget Status**: Visual indicators for budget categories
- **Spending Trends**: Monthly spending line chart
- **Bank Accounts**: Summary of connected accounts and balances

### 💰 Transactions (`/transactions`)
- **Add Transactions**: Modal form for new transactions
- **Edit Transactions**: In-place editing of existing transactions
- **Delete Transactions**: Remove unwanted transactions
- **Search & Filter**: Search by description, merchant, or notes
- **Category Filtering**: Filter by transaction category
- **Visual Charts**: Category breakdown and monthly trends
- **Transaction Types**: Support for income, expenses, and transfers

### 📊 Budgets (`/budgets`)
- **Monthly Budgets**: Set spending limits by category
- **Budget Tracking**: Real-time spending vs. budget comparison
- **Visual Indicators**: Color-coded progress bars
- **Over-budget Alerts**: Warning indicators for exceeded budgets
- **Budget Charts**: Bar charts comparing spent vs. limit amounts
- **Category Support**: All major expense categories

### 🎯 Savings Goals (`/savings-goals`)
- **Goal Creation**: Set target amounts and dates
- **Progress Tracking**: Visual progress bars with percentages
- **Status Management**: Active, completed, and overdue goals
- **Amount Addition**: Add funds to goals incrementally
- **Goal Charts**: Doughnut charts showing goal distribution
- **Overdue Notifications**: Visual indicators for missed targets

### 🏦 Bank Accounts (`/bank-accounts`)
- **Account Management**: Add, edit, and delete bank accounts
- **Balance Tracking**: Current balance monitoring
- **Account Types**: Checking, savings, and credit card support
- **Bank Integration**: Support for major banks (Chase, Wells Fargo, BoA)
- **Sync Functionality**: Mock API integration for transaction sync
- **Balance Charts**: Visual representation of account balances

### 📤 CSV Upload (`/upload-csv`)
- **File Import**: Upload transaction data from CSV files
- **Auto-categorization**: Automatic transaction categorization
- **Data Validation**: Input validation and error handling
- **Batch Processing**: Process multiple transactions at once

## 🔧 API Endpoints

### Authentication & Users
- `GET /` - Home page redirect
- `GET /dashboard` - Dashboard view
- `GET /transactions` - Transactions view
- `GET /budgets` - Budgets view
- `GET /savings-goals` - Savings goals view
- `GET /bank-accounts` - Bank accounts view
- `GET /upload-csv` - CSV upload view

### Transactions API
- `GET /api/transactions/user/{username}` - Get user transactions
- `GET /api/transactions/user/{username}/recent` - Get recent transactions
- `GET /api/transactions/user/{username}/expenses` - Get expenses
- `GET /api/transactions/user/{username}/income` - Get income
- `POST /api/transactions/user/{username}` - Add transaction
- `PUT /api/transactions/{id}` - Update transaction
- `DELETE /api/transactions/{id}` - Delete transaction
- `POST /api/transactions/categorize` - Categorize transaction

### Budgets API
- `GET /api/budgets/user/{username}` - Get user budgets
- `GET /api/budgets/user/{username}/current-month` - Get current month budgets
- `POST /api/budgets/user/{username}` - Create budget
- `PUT /api/budgets/{id}` - Update budget
- `DELETE /api/budgets/{id}` - Delete budget

### Savings Goals API
- `GET /api/savings-goals/user/{username}` - Get user goals
- `POST /api/savings-goals/user/{username}` - Create goal
- `PUT /api/savings-goals/{id}` - Update goal
- `DELETE /api/savings-goals/{id}` - Delete goal
- `POST /api/savings-goals/{id}/add-amount` - Add amount to goal

### Bank Accounts API
- `GET /api/bank-accounts/user/{username}` - Get user accounts
- `POST /api/bank-accounts/user/{username}` - Create account
- `PUT /api/bank-accounts/{id}` - Update account
- `DELETE /api/bank-accounts/{id}` - Delete account
- `POST /api/bank-accounts/{id}/sync` - Sync account

### Dashboard API
- `GET /api/dashboard/user/{username}` - Get dashboard data
- `GET /api/dashboard/user/{username}/current-month` - Get current month data
- `GET /api/dashboard/user/{username}/category-breakdown` - Get category breakdown
- `GET /api/dashboard/user/{username}/budget-status` - Get budget status
- `GET /api/dashboard/user/{username}/savings-goals` - Get savings goals

## 🗄️ Database Schema

### Core Entities
- **User**: User accounts with authentication and roles
- **Transaction**: Financial transactions with categorization and metadata
- **BankAccount**: Connected bank accounts with balance tracking
- **Budget**: Monthly budget limits by category
- **SavingsGoal**: Savings targets with progress tracking

### Key Relationships
- User has many Transactions, BankAccounts, Budgets, and SavingsGoals
- Transaction belongs to User and optionally BankAccount
- Budget and SavingsGoal belong to User
- All entities include audit fields (createdAt, updatedAt)

## 🎨 User Interface Features

### Modern Design
- **Responsive Layout**: Works on desktop, tablet, and mobile
- **Bootstrap 5**: Latest Bootstrap framework for modern styling
- **Font Awesome Icons**: Professional icon set throughout the interface
- **Color Coding**: Intuitive color schemes for different states
- **Card-based Layout**: Clean, organized information presentation

### Interactive Elements
- **Charts & Graphs**: Chart.js integration for data visualization
- **Progress Bars**: Visual progress indicators for goals and budgets
- **Modal Dialogs**: Clean forms for adding/editing data
- **Real-time Updates**: Dynamic content loading and updates
- **Hover Effects**: Interactive elements with smooth transitions

### Data Visualization
- **Pie Charts**: Category breakdown and goal distribution
- **Bar Charts**: Budget comparison and spending analysis
- **Line Charts**: Monthly trends and spending patterns
- **Progress Bars**: Goal progress and budget utilization
- **Status Indicators**: Color-coded status for different states

## 🔒 Security Features

### Current Implementation
- **Input Validation**: Server-side validation for all inputs
- **SQL Injection Protection**: JPA/Hibernate with parameterized queries
- **XSS Protection**: Thymeleaf template engine with built-in protection
- **CSRF Ready**: Spring Security configuration ready for CSRF protection

### Planned Features
- **JWT Authentication**: Token-based authentication system
- **Password Hashing**: Secure password storage with bcrypt
- **Role-based Access**: User roles and permissions
- **API Rate Limiting**: Request throttling and protection
- **Data Encryption**: Sensitive data encryption at rest

## 📊 Sample Data

The application automatically initializes with realistic sample data:

### Sample Transactions
- **Income**: Salary, freelance work, investment dividends
- **Food & Dining**: Groceries, restaurants, coffee shops
- **Transportation**: Gas, Uber rides, parking
- **Shopping**: Amazon, clothing, electronics
- **Entertainment**: Netflix, movies, concerts
- **Health & Fitness**: Gym membership, doctor visits, pharmacy
- **Utilities**: Electric, internet, water bills
- **Other**: Haircuts, home maintenance

### Sample Budgets
- Food & Dining: $600/month
- Transportation: $300/month
- Shopping: $400/month
- Entertainment: $200/month
- Health & Fitness: $150/month
- Utilities: $250/month
- Other: $300/month

### Sample Savings Goals
- Emergency Fund: $10,000 (35% complete)
- Vacation Fund: $3,000 (40% complete)
- New Car: $8,000 (25% complete)
- Home Renovation: $15,000 (20% complete)

### Sample Bank Accounts
- Chase Bank Checking: $2,500
- Wells Fargo Savings: $5,000

## 🚀 Getting Started Guide

### 1. First Time Setup
1. Start the application
2. Navigate to `http://localhost:8080`
3. The system automatically creates demo data
4. Use demo credentials to log in

### 2. Exploring Features
1. **Dashboard**: Start here to see your financial overview
2. **Transactions**: Add your first transaction
3. **Budgets**: Set up monthly spending limits
4. **Savings Goals**: Create your first savings goal
5. **Bank Accounts**: Connect your bank accounts

### 3. Adding Your Data
1. **Transactions**: Use the "Add Transaction" button
2. **Budgets**: Set realistic monthly limits
3. **Goals**: Create achievable savings targets
4. **Accounts**: Add your actual bank information

### 4. Regular Usage
1. **Daily**: Add new transactions as they occur
2. **Weekly**: Review budget status and goal progress
3. **Monthly**: Adjust budgets and create new goals
4. **Quarterly**: Review spending patterns and adjust strategies

## 🧪 Testing the Application

### Manual Testing
1. **Navigation**: Test all menu links and page transitions
2. **Forms**: Test all input forms with valid and invalid data
3. **Charts**: Verify chart rendering and data accuracy
4. **Responsiveness**: Test on different screen sizes

### API Testing
1. **Endpoints**: Test all API endpoints with Postman or similar tools
2. **Data Validation**: Test with various input scenarios
3. **Error Handling**: Test error conditions and edge cases

## 🔧 Configuration Options

### Application Properties
```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/finance_tracker
spring.datasource.username=your_username
spring.datasource.password=your_password

# Features
app.banking.api.enabled=true
app.categorization.ml.enabled=true
app.dashboard.refresh-interval=30000
app.transaction.auto-categorize=true

# File Upload
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

### Environment Variables
- `DB_HOST`: Database host (default: localhost)
- `DB_PORT`: Database port (default: 3306)
- `DB_NAME`: Database name (default: finance_tracker)
- `DB_USER`: Database username
- `DB_PASSWORD`: Database password

## 📈 Performance Features

### Optimization
- **Lazy Loading**: Efficient data loading for large datasets
- **Caching**: Spring Boot caching for frequently accessed data
- **Database Indexing**: Optimized database queries
- **Pagination**: Efficient handling of large transaction lists

### Monitoring
- **Spring Boot Actuator**: Built-in monitoring endpoints
- **Health Checks**: Database and application health monitoring
- **Metrics**: Performance metrics and application statistics
- **Logging**: Comprehensive logging for debugging

## 🚀 Deployment

### Production Deployment
1. **Database Setup**: Configure production MySQL database
2. **Environment Variables**: Set production configuration
3. **Build Application**: `mvn clean package`
4. **Deploy JAR**: Run the generated JAR file
5. **Reverse Proxy**: Configure Nginx or Apache if needed

### Docker Deployment (Future)
```bash
docker build -t finance-tracker .
docker run -p 8080:8080 finance-tracker
```

### Cloud Deployment
- **AWS**: Deploy to EC2 or Elastic Beanstalk
- **Azure**: Deploy to App Service
- **Google Cloud**: Deploy to App Engine
- **Heroku**: Deploy using Heroku CLI

## 🤝 Contributing

### Development Setup
1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

### Code Standards
- **Java**: Follow Google Java Style Guide
- **HTML**: Use semantic HTML5 elements
- **CSS**: Follow BEM methodology
- **JavaScript**: Use ES6+ features and consistent formatting

## 🐛 Troubleshooting

### Common Issues
1. **Database Connection**: Verify MySQL is running and credentials are correct
2. **Port Conflicts**: Ensure port 8080 is available
3. **Java Version**: Verify Java 17+ is installed
4. **Memory Issues**: Increase JVM heap size if needed

### Debug Mode
Enable debug logging in `application.properties`:
```properties
logging.level.com.example.finance=DEBUG
logging.level.org.springframework.web=DEBUG
```

### Support
- Check the application logs for error details
- Verify database connectivity and permissions
- Test API endpoints individually
- Review browser console for JavaScript errors

## 📚 Additional Resources

### Documentation
- [Spring Boot Reference](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Bootstrap 5 Documentation](https://getbootstrap.com/docs/5.0/)
- [Chart.js Documentation](https://www.chartjs.org/docs/)
- [MySQL Documentation](https://dev.mysql.com/doc/)

### Learning Resources
- Spring Boot tutorials and guides
- Bootstrap 5 responsive design tutorials
- Chart.js data visualization examples
- Personal finance management best practices

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🙏 Acknowledgments

- **Spring Boot Team**: Excellent framework and documentation
- **Bootstrap Team**: Modern, responsive UI components
- **Chart.js Team**: Powerful charting library
- **Font Awesome**: Professional icon set
- **MySQL Team**: Reliable database system

## 🔮 Future Enhancements

### Planned Features
- [ ] **Mobile Application**: Native iOS and Android apps
- [ ] **Advanced Analytics**: Machine learning insights and predictions
- [ ] **Investment Tracking**: Portfolio management and analysis
- [ ] **Bill Reminders**: Automated bill payment reminders
- [ ] **Tax Reporting**: Tax preparation and reporting tools
- [ ] **Multi-currency**: Support for international currencies
- [ ] **Advanced Security**: Two-factor authentication and encryption
- [ ] **API Rate Limiting**: Request throttling and protection
- [ ] **Webhook Support**: Real-time notifications and integrations
- [ ] **Data Export/Import**: Advanced data migration tools

### Technical Improvements
- [ ] **Microservices**: Break down into smaller, focused services
- [ ] **Event Sourcing**: Implement event-driven architecture
- [ ] **GraphQL**: Add GraphQL API for flexible data queries
- [ ] **Real-time Updates**: WebSocket support for live updates
- [ ] **Advanced Caching**: Redis integration for performance
- [ ] **Monitoring**: Prometheus and Grafana integration
- [ ] **CI/CD**: Automated testing and deployment pipelines

---

**Ready to take control of your finances? Start using the Personal Finance Tracker today!** 🚀

## Features

### 🏦 Banking Integration
- Connect multiple bank accounts
- Automatic transaction synchronization
- Support for major banks (Chase, Wells Fargo, Bank of America)
- Secure API credential management

### 🤖 ML-Based Categorization
- Intelligent transaction categorization using pattern matching
- Merchant-specific categorization rules
- Confidence scoring for categorization accuracy
- Manual categorization override capabilities

### 📊 Interactive Dashboards
- Real-time financial overview
- Category-wise expense breakdown
- Monthly budget tracking
- Savings goals progress
- Spending trends analysis
- Income vs expenses comparison

### 💰 Budget Management
- Monthly budget setting by category
- Real-time budget tracking
- Over-budget alerts
- Budget vs actual spending analysis

### 🎯 Savings Goals
- Goal setting with target amounts and dates
- Progress tracking with visual indicators
- Goal completion status
- Overdue goal notifications

### 🔍 Transaction Management
- Add, edit, and delete transactions
- Search and filter capabilities
- Recurring transaction detection
- Transaction notes and tags
- Export functionality

## Technology Stack

- **Backend**: Spring Boot 3.5.4, Java 17
- **Database**: MySQL 8.0
- **Frontend**: Thymeleaf, Bootstrap 5, Chart.js
- **Security**: Spring Security (planned)
- **APIs**: RESTful APIs with JSON
- **Build Tool**: Maven

## Prerequisites

- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher

## Installation & Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd finance
```

### 2. Database Setup
Create a MySQL database and update the configuration in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/finance_tracker
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 3. Build and Run
```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

### 4. Access the Application
Open your browser and navigate to:
```
http://localhost:8080
```

## API Endpoints

### Transactions
- `GET /api/transactions/user/{username}` - Get user transactions
- `GET /api/transactions/user/{username}/recent` - Get recent transactions
- `GET /api/transactions/user/{username}/expenses` - Get expenses
- `GET /api/transactions/user/{username}/income` - Get income
- `POST /api/transactions/user/{username}` - Add transaction
- `PUT /api/transactions/{id}` - Update transaction
- `DELETE /api/transactions/{id}` - Delete transaction

### Dashboard
- `GET /api/dashboard/user/{username}` - Get dashboard data
- `GET /api/dashboard/user/{username}/current-month` - Get current month data
- `GET /api/dashboard/user/{username}/category-breakdown` - Get category breakdown
- `GET /api/dashboard/user/{username}/budget-status` - Get budget status
- `GET /api/dashboard/user/{username}/savings-goals` - Get savings goals

### Categorization
- `POST /api/transactions/categorize` - Categorize transaction
- `POST /api/transactions/{id}/recategorize` - Recategorize transaction

## Database Schema

### Core Entities
- **User**: User accounts with authentication
- **Transaction**: Financial transactions with categorization
- **BankAccount**: Connected bank accounts
- **Budget**: Monthly budget limits by category
- **SavingsGoal**: Savings targets and progress

### Key Relationships
- User has many Transactions
- User has many BankAccounts
- User has many Budgets
- User has many SavingsGoals
- Transaction belongs to User and optionally BankAccount

## Configuration

### Application Properties
Key configuration options in `application.properties`:

```properties
# Banking API
app.banking.api.enabled=true

# ML Categorization
app.categorization.ml.enabled=true

# Dashboard refresh interval (ms)
app.dashboard.refresh-interval=30000

# Auto-categorization
app.transaction.auto-categorize=true
```

## Security Features

- Password hashing (planned)
- JWT authentication (planned)
- Role-based access control (planned)
- API rate limiting (planned)
- Data encryption (planned)

## Banking API Integration

The application supports integration with major banking APIs:

### Supported Banks
- Chase Bank
- Wells Fargo
- Bank of America
- Generic API support for other banks

### Integration Features
- OAuth 2.0 authentication
- Transaction synchronization
- Account balance updates
- Secure credential storage

## ML-Based Categorization

### Categorization Algorithm
- Keyword-based pattern matching
- Merchant-specific rules
- Confidence scoring
- Learning from user corrections

### Supported Categories
- Food & Dining
- Transportation
- Shopping
- Entertainment
- Healthcare
- Utilities
- Housing
- Income

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## Testing

Run the test suite:
```bash
mvn test
```

## Deployment

### Production Deployment
1. Set up a production MySQL database
2. Configure environment variables
3. Build the application: `mvn clean package`
4. Deploy the JAR file to your server
5. Run: `java -jar finance-0.0.1-SNAPSHOT.jar`

### Docker Deployment (Future)
```bash
docker build -t finance-tracker .
docker run -p 8080:8080 finance-tracker
```

## Monitoring

The application includes Spring Boot Actuator for monitoring:
- Health checks: `/actuator/health`
- Application metrics: `/actuator/metrics`
- Application info: `/actuator/info`

## Future Enhancements

- [ ] Mobile application
- [ ] Advanced analytics and reporting
- [ ] Investment tracking
- [ ] Bill reminders
- [ ] Tax reporting
- [ ] Multi-currency support
- [ ] Advanced security features
- [ ] API rate limiting
- [ ] Webhook support
- [ ] Data export/import

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the documentation

## Acknowledgments

- Spring Boot team for the excellent framework
- Bootstrap team for the UI components
- Chart.js team for the visualization library
- MySQL team for the database
