import React, { useState, useEffect } from 'react';
import { useAuth } from '@/hooks/useAuth';
import { DataTable } from '@/components/ui/data-table';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Badge } from '@/components/ui/badge';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import { Alert, AlertDescription } from '@/components/ui/alert';
import {
  Users,
  Plus,
  Edit,
  Eye,
  CheckSquare,
  X,
  AlertCircle,
  Clock,
  Loader2,
} from 'lucide-react';
import { cn } from '@/lib/utils';
import { Investor, TableColumn, TableQuery, MakerCheckerStatus } from '@shared/types';
import { mastersApi } from '@/lib/apiClient';

interface InvestorFormData {
  name: string;
  email: string;
  mobile: string;
  amcId: string;
  kycStatus: 'pending' | 'completed' | 'rejected';
  isActive: boolean;
}

export default function InvestorMaster() {
  const { user } = useAuth();
  const [activeTab, setActiveTab] = useState<'live' | 'pending' | 'history'>('live');
  const [investors, setInvestors] = useState<Investor[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isDialogOpen, setIsDialogOpen] = useState(false);
  const [editingInvestor, setEditingInvestor] = useState<Investor | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [formData, setFormData] = useState<InvestorFormData>({
    name: '',
    email: '',
    mobile: '',
    amcId: '',
    kycStatus: 'pending',
    isActive: true,
  });
  const [formErrors, setFormErrors] = useState<Record<string, string>>({});
  const [query, setQuery] = useState<TableQuery>({
    page: 1,
    limit: 10,
  });

  useEffect(() => {
    loadInvestors();
  }, [activeTab, query]);

  const loadInvestors = async () => {
    setIsLoading(true);
    try {
      const data = await mastersApi.getInvestors({
        page: query.page,
        limit: query.limit,
        search: query.search,
        status: query.status as any,
      });
      
      setInvestors(data.items || []);
      
      // Update pagination info if available
      if (data.pagination) {
        setQuery(prev => ({
          ...prev,
          total: data.pagination.total,
          totalPages: data.pagination.totalPages,
        }));
      }
    } catch (error) {
      console.error('Error loading investors:', error);
    } finally {
      setIsLoading(false);
    }
  };

  const setMockInvestors = () => {
    const mockInvestors: Investor[] = [
      {
        id: '1',
        name: 'Rajesh Kumar',
        email: 'rajesh@example.com',
        mobile: '+91-9876543210',
        amcId: 'amc_1',
        amcName: 'HDFC Mutual Fund',
        kycStatus: 'completed',
        isActive: true,
        createdAt: new Date('2024-01-10T10:30:00'),
        updatedAt: new Date('2024-01-10T10:30:00'),
        makerChecker: {
          id: 'mc_1',
          status: 'approved',
          makerId: '2',
          makerName: 'John Maker',
          checkerId: '1',
          checkerName: 'Admin Checker',
          createdAt: new Date('2024-01-10T10:30:00'),
          updatedAt: new Date('2024-01-10T11:00:00'),
          data: {},
        },
      },
      {
        id: '2',
        name: 'Priya Sharma',
        email: 'priya@example.com',
        mobile: '+91-9876543211',
        amcId: 'amc_2',
        amcName: 'ICICI Prudential',
        kycStatus: 'pending',
        isActive: true,
        createdAt: new Date('2024-01-12T14:20:00'),
        updatedAt: new Date('2024-01-12T14:20:00'),
        makerChecker: {
          id: 'mc_2',
          status: activeTab === 'pending' ? 'pending' : 'approved',
          makerId: '2',
          makerName: 'John Maker',
          checkerId: activeTab === 'live' ? '1' : undefined,
          checkerName: activeTab === 'live' ? 'Admin Checker' : undefined,
          createdAt: new Date('2024-01-12T14:20:00'),
          updatedAt: activeTab === 'live' ? new Date('2024-01-12T15:00:00') : undefined,
          data: {},
        },
      },
      {
        id: '3',
        name: 'Amit Patel',
        email: 'amit@example.com',
        mobile: '+91-9876543212',
        amcId: 'amc_1',
        amcName: 'HDFC Mutual Fund',
        kycStatus: 'rejected',
        isActive: false,
        createdAt: new Date('2024-01-11T09:15:00'),
        updatedAt: new Date('2024-01-11T16:30:00'),
        makerChecker: {
          id: 'mc_3',
          status: 'rejected',
          makerId: '2',
          makerName: 'John Maker',
          checkerId: '1',
          checkerName: 'Admin Checker',
          createdAt: new Date('2024-01-11T09:15:00'),
          updatedAt: new Date('2024-01-11T16:30:00'),
          reason: 'Incomplete KYC documentation',
          data: {},
        },
      },
    ];

    // Filter based on active tab
    if (activeTab === 'live') {
      setInvestors(mockInvestors.filter(inv => inv.makerChecker.status === 'approved'));
    } else if (activeTab === 'pending') {
      setInvestors(mockInvestors.filter(inv => inv.makerChecker.status === 'pending'));
    } else {
      setInvestors(mockInvestors);
    }
  };

  const validateForm = (): boolean => {
    const errors: Record<string, string> = {};

    if (!formData.name.trim()) {
      errors.name = 'Name is required';
    }

    if (!formData.email.trim()) {
      errors.email = 'Email is required';
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) {
      errors.email = 'Please enter a valid email address';
    }

    if (!formData.mobile.trim()) {
      errors.mobile = 'Mobile number is required';
    } else if (!/^[+]?[\d\s-()]+$/.test(formData.mobile)) {
      errors.mobile = 'Please enter a valid mobile number';
    }

    if (!formData.amcId) {
      errors.amcId = 'AMC selection is required';
    }

    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!validateForm()) return;

    setIsSubmitting(true);
    try {
      const url = editingInvestor 
        ? `/api/masters/investors/${editingInvestor.id}`
        : '/api/masters/investors';
      
      const method = editingInvestor ? 'PUT' : 'POST';

      const response = await fetch(url, {
        method,
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('capvest_token')}`,
        },
        body: JSON.stringify(formData),
      });

      if (response.ok) {
        const data = await response.json();
        // Show success message
        setIsDialogOpen(false);
        resetForm();
        loadInvestors();
      } else {
        const error = await response.json();
        throw new Error(error.message || 'Failed to save investor');
      }
    } catch (error: any) {
      console.error('Save investor error:', error);
      // Show error message
    } finally {
      setIsSubmitting(false);
    }
  };

  const resetForm = () => {
    setFormData({
      name: '',
      email: '',
      mobile: '',
      amcId: '',
      kycStatus: 'pending',
      isActive: true,
    });
    setFormErrors({});
    setEditingInvestor(null);
  };

  const handleEdit = (investor: Investor) => {
    setEditingInvestor(investor);
    setFormData({
      name: investor.name,
      email: investor.email,
      mobile: investor.mobile,
      amcId: investor.amcId,
      kycStatus: investor.kycStatus,
      isActive: investor.isActive,
    });
    setIsDialogOpen(true);
  };

  const handleApprove = async (investor: Investor) => {
    try {
      await mastersApi.approveInvestor(investor.id);
      
      // Refresh the list
      loadInvestors();
      
      return true;
    } catch (error) {
      console.error('Error approving investor:', error);
      throw error;
    }
  };

  const handleReject = async (investor: Investor, reason: string) => {
    try {
      await mastersApi.rejectInvestor(investor.id, reason);
      
      // Refresh the list
      loadInvestors();
      
      return true;
    } catch (error) {
      console.error('Error rejecting investor:', error);
      throw error;
    }
  };

  const getStatusBadge = (status: MakerCheckerStatus) => {
    const statusConfig = {
      draft: { label: 'Draft', className: 'bg-gray-100 text-gray-700' },
      pending: { label: 'Pending', className: 'bg-yellow-100 text-yellow-700' },
      approved: { label: 'Approved', className: 'bg-green-100 text-green-700' },
      rejected: { label: 'Rejected', className: 'bg-red-100 text-red-700' },
      deleted: { label: 'Deleted', className: 'bg-gray-100 text-gray-700' },
      reversed: { label: 'Reversed', className: 'bg-purple-100 text-purple-700' },
    };

    const config = statusConfig[status];
    return <Badge className={config.className}>{config.label}</Badge>;
  };

  const columns: TableColumn[] = [
    {
      id: 'name',
      key: 'name',
      label: 'Name',
      type: 'text',
      sortable: true,
    },
    {
      id: 'email',
      key: 'email',
      label: 'Email',
      type: 'text',
      sortable: true,
    },
    {
      id: 'mobile',
      key: 'mobile',
      label: 'Mobile',
      type: 'text',
    },
    {
      id: 'amcName',
      key: 'amcName',
      label: 'AMC',
      type: 'text',
      sortable: true,
    },
    {
      id: 'kycStatus',
      key: 'kycStatus',
      label: 'KYC Status',
      type: 'badge',
      sortable: true,
    },
    {
      id: 'status',
      key: 'makerChecker.status',
      label: 'Status',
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

  const renderActions = (investor: Investor) => {
    const canEdit = user?.permissions.some(p => p.module === 'investors' && p.actions.includes('update'));
    const canApprove = user?.permissions.some(p => p.module === 'investors' && p.actions.includes('approve'));

    return (
      <div className="flex gap-2">
        {activeTab === 'pending' && canApprove && (
          <>
            <Button
              size="sm"
              variant="outline"
              className="text-green-600 border-green-600 hover:bg-green-50"
              onClick={() => handleApprove(investor)}
            >
              <CheckSquare className="h-4 w-4" />
            </Button>
            <Button
              size="sm"
              variant="outline"
              className="text-red-600 border-red-600 hover:bg-red-50"
              onClick={() => handleReject(investor, 'Rejected by checker')}
            >
              <X className="h-4 w-4" />
            </Button>
          </>
        )}
        {(activeTab === 'live' || activeTab === 'history') && (
          <Button
            size="sm"
            variant="outline"
            onClick={() => handleEdit(investor)}
            disabled={!canEdit}
          >
            <Eye className="h-4 w-4" />
          </Button>
        )}
      </div>
    );
  };

  const canCreate = user?.permissions.some(p => p.module === 'investors' && p.actions.includes('create'));

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-foreground">Investor Master</h1>
          <p className="text-capvest-gray">Manage investor registrations and KYC information</p>
        </div>
        {canCreate && (
          <Dialog open={isDialogOpen} onOpenChange={setIsDialogOpen}>
            <DialogTrigger asChild>
              <Button className="bg-capvest-blue hover:bg-capvest-blue-dark">
                <Plus className="h-4 w-4 mr-2" />
                Add Investor
              </Button>
            </DialogTrigger>
            <DialogContent className="sm:max-w-md">
              <DialogHeader>
                <DialogTitle>
                  {editingInvestor ? 'Edit Investor' : 'Add New Investor'}
                </DialogTitle>
                <DialogDescription>
                  Enter investor details. All changes require approval.
                </DialogDescription>
              </DialogHeader>

              <form onSubmit={handleSubmit} className="space-y-4">
                <div className="space-y-2">
                  <Label htmlFor="name">Full Name</Label>
                  <Input
                    id="name"
                    value={formData.name}
                    onChange={(e) => setFormData(prev => ({ ...prev, name: e.target.value }))}
                    className={cn(formErrors.name && 'border-red-500')}
                    placeholder="Enter full name"
                  />
                  {formErrors.name && (
                    <p className="text-sm text-red-500">{formErrors.name}</p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="email">Email</Label>
                  <Input
                    id="email"
                    type="email"
                    value={formData.email}
                    onChange={(e) => setFormData(prev => ({ ...prev, email: e.target.value }))}
                    className={cn(formErrors.email && 'border-red-500')}
                    placeholder="Enter email address"
                  />
                  {formErrors.email && (
                    <p className="text-sm text-red-500">{formErrors.email}</p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="mobile">Mobile Number</Label>
                  <Input
                    id="mobile"
                    value={formData.mobile}
                    onChange={(e) => setFormData(prev => ({ ...prev, mobile: e.target.value }))}
                    className={cn(formErrors.mobile && 'border-red-500')}
                    placeholder="+91-9876543210"
                  />
                  {formErrors.mobile && (
                    <p className="text-sm text-red-500">{formErrors.mobile}</p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="amcId">AMC</Label>
                  <Select
                    value={formData.amcId}
                    onValueChange={(value) => setFormData(prev => ({ ...prev, amcId: value }))}
                  >
                    <SelectTrigger className={cn(formErrors.amcId && 'border-red-500')}>
                      <SelectValue placeholder="Select AMC" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="amc_1">HDFC Mutual Fund</SelectItem>
                      <SelectItem value="amc_2">ICICI Prudential</SelectItem>
                      <SelectItem value="amc_3">SBI Mutual Fund</SelectItem>
                      <SelectItem value="amc_4">Reliance Mutual Fund</SelectItem>
                    </SelectContent>
                  </Select>
                  {formErrors.amcId && (
                    <p className="text-sm text-red-500">{formErrors.amcId}</p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="kycStatus">KYC Status</Label>
                  <Select
                    value={formData.kycStatus}
                    onValueChange={(value: any) => setFormData(prev => ({ ...prev, kycStatus: value }))}
                  >
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="pending">Pending</SelectItem>
                      <SelectItem value="completed">Completed</SelectItem>
                      <SelectItem value="rejected">Rejected</SelectItem>
                    </SelectContent>
                  </Select>
                </div>

                <Alert>
                  <AlertCircle className="h-4 w-4" />
                  <AlertDescription>
                    This record will be submitted for approval and will not be visible in the live data until approved.
                  </AlertDescription>
                </Alert>

                <DialogFooter>
                  <Button type="button" variant="outline" onClick={() => setIsDialogOpen(false)}>
                    Cancel
                  </Button>
                  <Button type="submit" disabled={isSubmitting}>
                    {isSubmitting ? (
                      <>
                        <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                        Saving...
                      </>
                    ) : (
                      editingInvestor ? 'Update' : 'Create'
                    )}
                  </Button>
                </DialogFooter>
              </form>
            </DialogContent>
          </Dialog>
        )}
      </div>

      {/* Tabs for different views */}
      <Tabs value={activeTab} onValueChange={(value: any) => setActiveTab(value)}>
        <TabsList>
          <TabsTrigger value="live" className="flex items-center gap-2">
            <CheckSquare className="h-4 w-4" />
            Live Records
          </TabsTrigger>
          <TabsTrigger value="pending" className="flex items-center gap-2">
            <Clock className="h-4 w-4" />
            Pending Approval
          </TabsTrigger>
          <TabsTrigger value="history" className="flex items-center gap-2">
            <Users className="h-4 w-4" />
            All Records
          </TabsTrigger>
        </TabsList>

        <TabsContent value={activeTab} className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Users className="h-5 w-5 text-capvest-blue" />
                {activeTab === 'live' ? 'Live Investors' : 
                 activeTab === 'pending' ? 'Pending Approvals' : 'All Investor Records'}
              </CardTitle>
            </CardHeader>
            <CardContent>
              <DataTable
                data={investors}
                columns={columns}
                isLoading={isLoading}
                page={query.page}
                limit={query.limit}
                onPageChange={(page) => setQuery(prev => ({ ...prev, page }))}
                onSearchChange={(search) => setQuery(prev => ({ ...prev, search, page: 1 }))}
                actions={renderActions}
              />
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>
  );
}
