import { RequestHandler } from "express";
import { KPICard, ApprovalItem } from "@shared/types";

interface DashboardStats {
  totalInvestors: number;
  totalTransactions: number;
  pendingApprovals: number;
  totalAMCs: number;
  todayTransactions: number;
  monthlyGrowth: number;
}

const mockStats: DashboardStats = {
  totalInvestors: 12543,
  totalTransactions: 89234,
  pendingApprovals: 23,
  totalAMCs: 45,
  todayTransactions: 156,
  monthlyGrowth: 12.5,
};

const mockKPIs: KPICard[] = [
  {
    id: '1',
    title: 'Total Investors',
    value: '12,543',
    trend: 'up',
    trendValue: '+2.5%',
    icon: 'Users',
    color: 'capvest-blue',
  },
  {
    id: '2',
    title: 'Total Transactions',
    value: '89,234',
    trend: 'up',
    trendValue: '+5.2%',
    icon: 'CreditCard',
    color: 'capvest-green',
  },
  {
    id: '3',
    title: 'Pending Approvals',
    value: '23',
    trend: 'down',
    trendValue: '-8 from yesterday',
    icon: 'CheckSquare',
    color: 'status-pending',
  },
  {
    id: '4',
    title: 'Active AMCs',
    value: '45',
    trend: 'neutral',
    trendValue: 'No change',
    icon: 'Building2',
    color: 'capvest-blue',
  },
];

const mockApprovals: ApprovalItem[] = [
  {
    id: '1',
    entity: 'Investor Master',
    action: 'Create New Investor',
    status: 'pending',
    maker: 'John Doe',
    createdAt: new Date('2024-01-15T10:30:00'),
    data: { name: 'Rajesh Kumar', email: 'rajesh@example.com' },
  },
  {
    id: '2',
    entity: 'AMC Master',
    action: 'Update AMC Details',
    status: 'pending',
    maker: 'Jane Smith',
    createdAt: new Date('2024-01-15T09:45:00'),
    data: { name: 'HDFC Mutual Fund', code: 'HDFC' },
  },
  {
    id: '3',
    entity: 'Transaction',
    action: 'Bulk Purchase Upload',
    status: 'approved',
    maker: 'Mike Johnson',
    checker: 'Sarah Wilson',
    createdAt: new Date('2024-01-14T15:20:00'),
    updatedAt: new Date('2024-01-15T08:30:00'),
    data: { fileName: 'purchase_batch_001.xlsx', recordCount: 250 },
  },
  {
    id: '4',
    entity: 'Investor Master',
    action: 'KYC Status Update',
    status: 'rejected',
    maker: 'Alex Brown',
    checker: 'Emily Davis',
    createdAt: new Date('2024-01-14T11:15:00'),
    updatedAt: new Date('2024-01-14T16:45:00'),
    reason: 'Incomplete documentation',
  },
  {
    id: '5',
    entity: 'Transaction',
    action: 'Purchase Transaction',
    status: 'pending',
    maker: 'David Wilson',
    createdAt: new Date('2024-01-15T08:20:00'),
    data: { investor: 'Priya Sharma', amount: 50000, scheme: 'HDFC Equity Fund' },
  },
  {
    id: '6',
    entity: 'AMC Master',
    action: 'Create New AMC',
    status: 'pending',
    maker: 'Lisa Chen',
    createdAt: new Date('2024-01-14T16:45:00'),
    data: { name: 'SBI Mutual Fund', code: 'SBI' },
  },
  {
    id: '7',
    entity: 'Investor Master',
    action: 'Update Contact Information',
    status: 'approved',
    maker: 'Robert Brown',
    checker: 'Maria Garcia',
    createdAt: new Date('2024-01-13T14:30:00'),
    updatedAt: new Date('2024-01-14T09:15:00'),
    data: { investor: 'Amit Patel', mobile: '+91-9876543210' },
  },
  {
    id: '8',
    entity: 'Transaction',
    action: 'SIP Registration',
    status: 'pending',
    maker: 'Jennifer Lee',
    createdAt: new Date('2024-01-15T07:10:00'),
    data: { investor: 'Neha Agarwal', amount: 5000, frequency: 'Monthly' },
  },
];

export const handleGetKPIs: RequestHandler = (req, res) => {
  try {
    // In a real application, calculate these based on user's license and AMC scope
    const userLicense = req.headers['x-license-type'] || 'AMC';
    
    // Simulate different KPIs based on license type
    let filteredKPIs = [...mockKPIs];
    
    if (userLicense === 'Distributor') {
      // Distributors might see different metrics
      filteredKPIs = filteredKPIs.map(kpi => {
        if (kpi.id === '4') {
          return { ...kpi, title: 'Partner AMCs', value: '12' };
        }
        return kpi;
      });
    }

    res.json({
      success: true,
      data: {
        stats: mockStats,
        kpis: filteredKPIs,
      }
    });
  } catch (error) {
    console.error('Get KPIs error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to fetch KPI data'
    });
  }
};

export const handleGetApprovals: RequestHandler = (req, res) => {
  try {
    const page = parseInt(req.query.page as string) || 1;
    const limit = parseInt(req.query.limit as string) || 10;
    const search = req.query.search as string || '';
    const status = req.query.status as string || '';

    let filteredApprovals = [...mockApprovals];

    // Apply search filter
    if (search) {
      filteredApprovals = filteredApprovals.filter(approval =>
        approval.entity.toLowerCase().includes(search.toLowerCase()) ||
        approval.action.toLowerCase().includes(search.toLowerCase()) ||
        approval.maker.toLowerCase().includes(search.toLowerCase())
      );
    }

    // Apply status filter
    if (status) {
      filteredApprovals = filteredApprovals.filter(approval =>
        approval.status === status
      );
    }

    // Sort by creation date (newest first)
    filteredApprovals.sort((a, b) => 
      new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
    );

    // Calculate pagination
    const total = filteredApprovals.length;
    const totalPages = Math.ceil(total / limit);
    const startIndex = (page - 1) * limit;
    const endIndex = startIndex + limit;
    const paginatedApprovals = filteredApprovals.slice(startIndex, endIndex);

    res.json({
      success: true,
      data: paginatedApprovals,
      total,
      page,
      limit,
      totalPages,
    });
  } catch (error) {
    console.error('Get approvals error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to fetch approvals data'
    });
  }
};

export const handleApprovalAction: RequestHandler = (req, res) => {
  try {
    const { id } = req.params;
    const { action, reason } = req.body; // action: 'approve' | 'reject'
    
    const approvalIndex = mockApprovals.findIndex(a => a.id === id);
    
    if (approvalIndex === -1) {
      return res.status(404).json({
        success: false,
        message: 'Approval record not found'
      });
    }

    const approval = mockApprovals[approvalIndex];
    
    if (approval.status !== 'pending') {
      return res.status(400).json({
        success: false,
        message: 'Only pending approvals can be processed'
      });
    }

    // Update approval status
    mockApprovals[approvalIndex] = {
      ...approval,
      status: action === 'approve' ? 'approved' : 'rejected',
      checker: 'Current User', // In real app, get from authenticated user
      updatedAt: new Date(),
      reason: action === 'reject' ? reason : undefined,
    };

    res.json({
      success: true,
      message: `Approval ${action}d successfully`,
      data: mockApprovals[approvalIndex]
    });
  } catch (error) {
    console.error('Approval action error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to process approval action'
    });
  }
};

export const handleGetRecentActivity: RequestHandler = (req, res) => {
  try {
    const recentTransactions = [
      { type: 'Purchase', amount: '₹50,000', investor: 'Rajesh Kumar', time: '2 mins ago' },
      { type: 'Redemption', amount: '₹25,000', investor: 'Priya Sharma', time: '15 mins ago' },
      { type: 'SIP', amount: '₹10,000', investor: 'Amit Patel', time: '32 mins ago' },
      { type: 'Purchase', amount: '₹75,000', investor: 'Sanjay Gupta', time: '1 hour ago' },
      { type: 'Redemption', amount: '₹15,000', investor: 'Neha Agarwal', time: '2 hours ago' },
    ];

    const recentInvestors = [
      { name: 'Sanjay Gupta', email: 'sanjay@example.com', status: 'KYC Pending' },
      { name: 'Neha Agarwal', email: 'neha@example.com', status: 'Active' },
      { name: 'Rohit Singh', email: 'rohit@example.com', status: 'KYC Pending' },
      { name: 'Kavita Sharma', email: 'kavita@example.com', status: 'Active' },
      { name: 'Vikram Patel', email: 'vikram@example.com', status: 'KYC Pending' },
    ];

    res.json({
      success: true,
      data: {
        recentTransactions,
        recentInvestors,
      }
    });
  } catch (error) {
    console.error('Get recent activity error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to fetch recent activity'
    });
  }
};
