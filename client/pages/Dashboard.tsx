import React, { useState, useEffect } from 'react';
import { useAuth } from '@/hooks/useAuth';
import { KPIGrid } from '@/components/ui/kpi-card';
import { DataTable } from '@/components/ui/data-table';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Users,
  CreditCard,
  CheckSquare,
  Building2,
  TrendingUp,
  Clock,
  AlertCircle,
  FileText,
} from 'lucide-react';
import { KPICard, ApprovalItem, TableColumn, TableQuery } from '@shared/types';
import { dashboardApi } from '@/lib/apiClient';

interface DashboardStats {
  totalInvestors: number;
  totalTransactions: number;
  pendingApprovals: number;
  totalAMCs: number;
  todayTransactions: number;
  monthlyGrowth: number;
}

export default function Dashboard() {
  const { user } = useAuth();
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [kpis, setKpis] = useState<KPICard[]>([]);
  const [approvals, setApprovals] = useState<ApprovalItem[]>([]);
  const [isLoadingKPIs, setIsLoadingKPIs] = useState(true);
  const [isLoadingApprovals, setIsLoadingApprovals] = useState(true);
  const [approvalsQuery, setApprovalsQuery] = useState<TableQuery>({
    page: 1,
    limit: 10,
  });

  useEffect(() => {
    loadDashboardData();
  }, []);

  useEffect(() => {
    loadApprovals();
  }, [approvalsQuery]);

  const loadDashboardData = async () => {
    setIsLoadingKPIs(true);
    try {
      const data = await dashboardApi.getKPIs();
      setStats(data);
      
      // Transform stats to KPICard format
      const kpiCards: KPICard[] = [
        {
          title: 'Total Investors',
          value: data.totalInvestors,
          icon: Users,
          trend: 'up',
          trendValue: '12%',
          description: 'From last month',
        },
        {
          title: 'Total Transactions',
          value: data.totalTransactions,
          icon: CreditCard,
          trend: 'up',
          trendValue: '8%',
          description: 'From last month',
        },
        {
          title: 'Pending Approvals',
          value: data.pendingApprovals,
          icon: AlertCircle,
          trend: data.pendingApprovals > 5 ? 'up' : 'down',
          trendValue: data.pendingApprovals > 5 ? 'High' : 'Low',
          description: 'Needs attention',
          variant: data.pendingApprovals > 5 ? 'destructive' : 'default',
        },
        {
          title: 'Total AMCs',
          value: data.totalAMCs,
          icon: Building2,
          trend: 'up',
          trendValue: '5%',
          description: 'From last quarter',
        },
      ];
      
      setKpis(kpiCards);
    } catch (error) {
      console.error('Error loading dashboard data:', error);
    } finally {
      setIsLoadingKPIs(false);
    }
  };

  const loadApprovals = async () => {
    setIsLoadingApprovals(true);
    try {
      const data = await dashboardApi.getApprovals({
        page: approvalsQuery.page,
        limit: approvalsQuery.limit,
        search: approvalsQuery.search,
      });
      
      setApprovals(data.items || []);
      // Update pagination info if available
      if (data.pagination) {
        setApprovalsQuery(prev => ({
          ...prev,
          total: data.pagination.total,
          totalPages: data.pagination.totalPages,
        }));
      }
    } catch (error) {
      console.error('Error loading approvals:', error);
    } finally {
      setIsLoadingApprovals(false);
    }
  };

  const setMockApprovals = () => {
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
    ];

    setApprovals(mockApprovals);
  };

  const approvalsColumns: TableColumn[] = [
    {
      id: 'entity',
      key: 'entity',
      label: 'Entity',
      type: 'text',
      sortable: true,
    },
    {
      id: 'action',
      key: 'action',
      label: 'Action',
      type: 'text',
      sortable: true,
    },
    {
      id: 'status',
      key: 'status',
      label: 'Status',
      type: 'badge',
      sortable: true,
    },
    {
      id: 'maker',
      key: 'maker',
      label: 'Maker',
      type: 'text',
      sortable: true,
    },
    {
      id: 'createdAt',
      key: 'createdAt',
      label: 'Created At',
      type: 'date',
      sortable: true,
    },
    {
      id: 'actions',
      key: 'actions',
      label: 'Actions',
      type: 'actions',
      align: 'center',
    },
  ];

  const handleApprovalAction = (approval: ApprovalItem, action: 'approve' | 'reject') => {
    console.log(`${action} approval:`, approval);
    // Implement approval/rejection logic
  };

  const renderApprovalActions = (approval: ApprovalItem) => {
    if (approval.status !== 'pending') return null;

    return (
      <div className="flex gap-2">
        <Button
          size="sm"
          variant="outline"
          className="text-green-600 border-green-600 hover:bg-green-50"
          onClick={() => handleApprovalAction(approval, 'approve')}
        >
          Approve
        </Button>
        <Button
          size="sm"
          variant="outline"
          className="text-red-600 border-red-600 hover:bg-red-50"
          onClick={() => handleApprovalAction(approval, 'reject')}
        >
          Reject
        </Button>
      </div>
    );
  };

  const formatWelcomeMessage = () => {
    const hour = new Date().getHours();
    let greeting = 'Good morning';
    if (hour >= 12 && hour < 17) greeting = 'Good afternoon';
    if (hour >= 17) greeting = 'Good evening';
    
    return `${greeting}, ${user?.firstName}!`;
  };

  return (
    <div className="space-y-6">
      {/* Welcome Header */}
      <div className="bg-gradient-to-r from-capvest-blue to-capvest-blue-dark text-white rounded-lg p-6">
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold">{formatWelcomeMessage()}</h1>
            <p className="text-capvest-blue-light mt-1">
              Here's what's happening with your mutual fund operations today.
            </p>
          </div>
          <div className="text-right">
            <p className="text-sm text-capvest-blue-light">License Type</p>
            <p className="font-medium">{user?.licenseType}</p>
          </div>
        </div>
      </div>

      {/* KPI Cards */}
      <div>
        <h2 className="text-lg font-semibold text-foreground mb-4">Key Performance Indicators</h2>
        <KPIGrid kpis={kpis} isLoading={isLoadingKPIs} />
      </div>

      {/* Quick Stats */}
      {stats && (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <Card>
            <CardContent className="p-6">
              <div className="flex items-center gap-4">
                <div className="p-3 bg-blue-50 rounded-lg">
                  <Clock className="h-6 w-6 text-blue-600" />
                </div>
                <div>
                  <p className="text-sm text-capvest-gray">Today's Transactions</p>
                  <p className="text-2xl font-bold text-foreground">{stats.todayTransactions}</p>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardContent className="p-6">
              <div className="flex items-center gap-4">
                <div className="p-3 bg-green-50 rounded-lg">
                  <TrendingUp className="h-6 w-6 text-green-600" />
                </div>
                <div>
                  <p className="text-sm text-capvest-gray">Monthly Growth</p>
                  <p className="text-2xl font-bold text-foreground">{stats.monthlyGrowth}%</p>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardContent className="p-6">
              <div className="flex items-center gap-4">
                <div className="p-3 bg-yellow-50 rounded-lg">
                  <AlertCircle className="h-6 w-6 text-yellow-600" />
                </div>
                <div>
                  <p className="text-sm text-capvest-gray">Requires Attention</p>
                  <p className="text-2xl font-bold text-foreground">{stats.pendingApprovals}</p>
                </div>
              </div>
            </CardContent>
          </Card>
        </div>
      )}

      {/* Approvals Inbox */}
      <Card>
        <CardHeader>
          <div className="flex items-center justify-between">
            <CardTitle className="flex items-center gap-2">
              <CheckSquare className="h-5 w-5 text-capvest-blue" />
              Approvals Inbox
            </CardTitle>
            <Button variant="outline" size="sm">
              View All
            </Button>
          </div>
        </CardHeader>
        <CardContent>
          <DataTable
            data={approvals}
            columns={approvalsColumns}
            isLoading={isLoadingApprovals}
            page={approvalsQuery.page}
            limit={approvalsQuery.limit}
            onPageChange={(page) => setApprovalsQuery(prev => ({ ...prev, page }))}
            onSearchChange={(search) => setApprovalsQuery(prev => ({ ...prev, search, page: 1 }))}
            actions={renderApprovalActions}
          />
        </CardContent>
      </Card>

      {/* Recent Activity */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <FileText className="h-5 w-5 text-capvest-blue" />
              Recent Transactions
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="space-y-3">
              {[
                { type: 'Purchase', amount: '₹50,000', investor: 'Rajesh Kumar', time: '2 mins ago' },
                { type: 'Redemption', amount: '₹25,000', investor: 'Priya Sharma', time: '15 mins ago' },
                { type: 'SIP', amount: '₹10,000', investor: 'Amit Patel', time: '32 mins ago' },
              ].map((transaction, index) => (
                <div key={index} className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                  <div>
                    <p className="font-medium">{transaction.type} - {transaction.amount}</p>
                    <p className="text-sm text-capvest-gray">{transaction.investor}</p>
                  </div>
                  <p className="text-sm text-capvest-gray">{transaction.time}</p>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Users className="h-5 w-5 text-capvest-blue" />
              Recent Investor Registrations
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="space-y-3">
              {[
                { name: 'Sanjay Gupta', email: 'sanjay@example.com', status: 'KYC Pending' },
                { name: 'Neha Agarwal', email: 'neha@example.com', status: 'Active' },
                { name: 'Rohit Singh', email: 'rohit@example.com', status: 'KYC Pending' },
              ].map((investor, index) => (
                <div key={index} className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                  <div>
                    <p className="font-medium">{investor.name}</p>
                    <p className="text-sm text-capvest-gray">{investor.email}</p>
                  </div>
                  <span className={`text-xs px-2 py-1 rounded-full ${
                    investor.status === 'Active' 
                      ? 'bg-green-100 text-green-800' 
                      : 'bg-yellow-100 text-yellow-800'
                  }`}>
                    {investor.status}
                  </span>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
