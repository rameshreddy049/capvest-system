// Simple script to start the backend server
import express from 'express';
import cors from 'cors';
import path from 'path';
import { fileURLToPath } from 'url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

// Mock data for demo
const mockLicenseTypes = [
  { id: '1', name: 'Asset Management Company', code: 'AMC', isActive: true },
  { id: '2', name: 'Distributor', code: 'Distributor', isActive: true },
  { id: '3', name: 'Transfer Agency', code: 'Transfer Agency', isActive: true },
];

const mockUsers = [
  {
    id: '1',
    username: 'admin',
    email: 'admin@capvest.com',
    password: 'password123',
    firstName: 'System',
    lastName: 'Administrator',
    licenseType: 'AMC',
    roles: ['admin', 'checker'],
    isActive: true,
    mfaEnabled: false,
  },
  {
    id: '2',
    username: 'maker1',
    email: 'maker@capvest.com',
    password: 'password123',
    firstName: 'John',
    lastName: 'Maker',
    licenseType: 'Distributor',
    roles: ['maker'],
    isActive: true,
    mfaEnabled: true,
  },
];

const app = express();
const PORT = 3001;

// Middleware
app.use(cors({
  origin: 'http://localhost:3000',
  credentials: true
}));
app.use(express.json());

// Add headers before the routes are defined
app.use(function (req, res, next) {
  // Website you wish to allow to connect
  res.setHeader('Access-Control-Allow-Origin', 'http://localhost:3000');
  // Request methods you wish to allow
  res.setHeader('Access-Control-Allow-Methods', 'GET, POST, OPTIONS, PUT, PATCH, DELETE');
  // Request headers you wish to allow
  res.setHeader('Access-Control-Allow-Headers', 'X-Requested-With,content-type,authorization');
  // Set to true if you need the website to include cookies in the requests sent
  // to the API (e.g. in case you use sessions)
  res.setHeader('Access-Control-Allow-Credentials', true);
  // Pass to next layer of middleware
  next();
});

// License types endpoint
app.get('/api/auth/license-types', (req, res) => {
  console.log('License types endpoint hit');
  // Return the array directly, not wrapped in an object
  res.json([
    { id: '1', name: 'Asset Management Company', code: 'AMC', isActive: true },
    { id: '2', name: 'Distributor', code: 'Distributor', isActive: true },
    { id: '3', name: 'Transfer Agency', code: 'Transfer Agency', isActive: true },
  ]);
});

// Login endpoint
app.post('/api/auth/login', (req, res) => {
  console.log('=== Login Request ===');
  console.log('Headers:', req.headers);
  console.log('Body:', req.body);
  console.log('=====================');
  
  const { username, password, licenseType } = req.body;
  
  // Log the received values and their types
  console.log('Received login attempt:', {
    username: { value: username, type: typeof username },
    password: { type: '*****' },
    licenseType: { value: licenseType, type: typeof licenseType }
  });
  
  // Basic validation
  if (!username || !password || !licenseType) {
    return res.status(400).json({
      success: false,
      message: 'Username, password, and license type are required'
    });
  }
  
  // Find user
  const user = mockUsers.find(u => 
    (u.username === username || u.email === username) && 
    u.password === password && 
    u.licenseType === licenseType
  );

  if (!user) {
    console.log('Login failed: Invalid credentials');
    return res.status(401).json({
      success: false,
      message: 'Invalid username, password, or license type'
    });
  }

  if (!user.isActive) {
    console.log('Login failed: Account inactive');
    return res.status(401).json({
      success: false,
      message: 'Account is inactive. Please contact administrator.'
    });
  }

  // If we get here, login is successful
  const { password: _, ...userWithoutPassword } = user;
  
  console.log('Login successful for user:', user.username);
  
  res.json({
    success: true,
    data: {
      user: userWithoutPassword,
      token: 'dummy-jwt-token',
      refreshToken: 'dummy-refresh-token',
      expiresIn: 3600
    }
  });
});

// Start server
app.listen(PORT, () => {
  console.log(`Backend server running on http://localhost:${PORT}`);
});
