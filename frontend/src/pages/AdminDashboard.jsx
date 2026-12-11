import { useCallback, useEffect, useMemo, useState } from 'react';

import {
    getAdminStatistics,
    getAdminUsers,
    updateUserStatus,
    getAdminJobs,
    deleteAdminJob
} from '../services/adminService';

import './AdminDashboard.css';

const PAGE_SIZE = 10;

function AdminDashboard() {
    const [statistics, setStatistics] = useState(null);

    const [users, setUsers] = useState([]);
    const [jobs, setJobs] = useState([]);

    const [userPage, setUserPage] = useState(0);
    const [jobPage, setJobPage] = useState(0);

    const [userTotalPages, setUserTotalPages] = useState(0);
    const [jobTotalPages, setJobTotalPages] = useState(0);

    const [userSearch, setUserSearch] = useState('');
    const [roleFilter, setRoleFilter] = useState('ALL');
    const [jobSearch, setJobSearch] = useState('');

    const [activeTab, setActiveTab] = useState('users');

    const [loading, setLoading] = useState(true);
    const [usersLoading, setUsersLoading] = useState(false);
    const [jobsLoading, setJobsLoading] = useState(false);

    const [updatingUserId, setUpdatingUserId] = useState(null);
    const [deletingJobId, setDeletingJobId] = useState(null);

    const [error, setError] = useState('');
    const [message, setMessage] = useState('');

    const loadStatistics = useCallback(async () => {
        const data = await getAdminStatistics();
        setStatistics(data);
    }, []);

    const loadUsers = useCallback(async () => {
        setUsersLoading(true);

        try {
            const data = await getAdminUsers(
                userPage,
                PAGE_SIZE,
                'createdAt',
                'desc'
            );

            setUsers(data.content || []);
            setUserTotalPages(data.totalPages || 0);
        } finally {
            setUsersLoading(false);
        }
    }, [userPage]);

    const loadJobs = useCallback(async () => {
        setJobsLoading(true);

        try {
            const data = await getAdminJobs(
                jobPage,
                PAGE_SIZE,
                'createdAt',
                'desc'
            );

            setJobs(data.content || []);
            setJobTotalPages(data.totalPages || 0);
        } finally {
            setJobsLoading(false);
        }
    }, [jobPage]);

    const loadDashboard = useCallback(async () => {
        setLoading(true);
        setError('');

        const results = await Promise.allSettled([
            loadStatistics(),
            loadUsers(),
            loadJobs()
        ]);

        if (results.some(result => result.status === 'rejected')) {
            setError(
                'Some dashboard information could not be loaded. Please refresh.'
            );
        }

        setLoading(false);
    }, [loadStatistics, loadUsers, loadJobs]);

    useEffect(() => {
        loadDashboard();
    }, [loadDashboard]);

    const handleUserStatus = async (user) => {
        const newStatus = !user.enabled;

        const confirmed = window.confirm(
            `Are you sure you want to ${newStatus ? 'activate' : 'deactivate'} ${user.fullName}?`
        );

        if (!confirmed) return;

        setUpdatingUserId(user.id);
        setError('');
        setMessage('');

        try {
            await updateUserStatus(user.id, newStatus);

            setUsers(previous =>
                previous.map(item =>
                    item.id === user.id
                        ? { ...item, enabled: newStatus }
                        : item
                )
            );

            setMessage(
                `${user.fullName} has been ${newStatus ? 'activated' : 'deactivated'} successfully.`
            );

            await loadStatistics();
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to update user status.'
            );
        } finally {
            setUpdatingUserId(null);
        }
    };

    const handleDeleteJob = async (job) => {
        const confirmed = window.confirm(
            `Are you sure you want to remove "${job.title}" from the platform?`
        );

        if (!confirmed) return;

        setDeletingJobId(job.id);
        setError('');
        setMessage('');

        try {
            await deleteAdminJob(job.id);

            setMessage(`${job.title} was removed successfully.`);

            await Promise.all([
                loadStatistics(),
                loadJobs()
            ]);
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to remove this job.'
            );
        } finally {
            setDeletingJobId(null);
        }
    };

    const filteredUsers = useMemo(() => {
        return users.filter(user => {
            const matchesRole =
                roleFilter === 'ALL' || user.role === roleFilter;

            const search = userSearch.toLowerCase();

            const matchesSearch =
                (user.fullName || '').toLowerCase().includes(search) ||
                (user.email || '').toLowerCase().includes(search);

            return matchesRole && matchesSearch;
        });
    }, [users, roleFilter, userSearch]);

    const filteredJobs = useMemo(() => {
        const search = jobSearch.toLowerCase();

        return jobs.filter(job =>
            (job.title || '').toLowerCase().includes(search) ||
            (job.companyName || '').toLowerCase().includes(search) ||
            (job.recruiterName || '').toLowerCase().includes(search)
        );
    }, [jobs, jobSearch]);

    const statCards = [
        { label: 'Total Users', value: statistics?.totalUsers, icon: '👥', type: 'blue' },
        { label: 'Candidates', value: statistics?.totalCandidates, icon: '🎓', type: 'green' },
        { label: 'Recruiters', value: statistics?.totalRecruiters, icon: '💼', type: 'orange' },
        { label: 'Total Jobs', value: statistics?.totalJobs, icon: '📋', type: 'purple' },
        { label: 'Active Jobs', value: statistics?.activeJobs, icon: '🟢', type: 'green' },
        { label: 'Closed Jobs', value: statistics?.closedJobs, icon: '📁', type: 'orange' },
        { label: 'Total Applications', value: statistics?.totalApplications, icon: '📨', type: 'blue' },
        { label: 'Pending Applications', value: statistics?.pendingApplications, icon: '⏳', type: 'orange' },
        { label: 'Accepted Applications', value: statistics?.acceptedApplications, icon: '✅', type: 'green' },
        { label: 'Rejected Applications', value: statistics?.rejectedApplications, icon: '❌', type: 'red' }
    ];

    const formatDate = (date) => {
        if (!date) return '—';

        return new Date(date).toLocaleDateString('en-IN', {
            day: 'numeric',
            month: 'short',
            year: 'numeric'
        });
    };

    const roleClass = (role) =>
        `role-badge role-${(role || '').toLowerCase()}`;

    if (loading) {
        return (
            <main className="admin-dashboard">
                <div className="admin-loading">
                    <div className="admin-spinner"></div>
                    Loading Admin Dashboard...
                </div>
            </main>
        );
    }

    return (
        <main className="admin-dashboard">

            <section className="admin-welcome">
                <div className="eyebrow">ADMINISTRATION PORTAL</div>
                <h1>Welcome to HireHub Admin!</h1>
                <p>
                    Monitor platform activity, manage users and oversee
                    recruitment operations from one place.
                </p>
            </section>

            {error && (
                <div className="admin-alert admin-alert-error">
                    {error}
                    <button onClick={() => setError('')}>×</button>
                </div>
            )}

            {message && (
                <div className="admin-alert admin-alert-success">
                    {message}
                    <button onClick={() => setMessage('')}>×</button>
                </div>
            )}

            <section>
                <div className="admin-section-title">
                    <h2>Platform Overview</h2>
                    <p>Here's what's happening across HireHub.</p>
                </div>

                <div className="admin-stats-grid">
                    {statCards.map(card => (
                        <div className="admin-stat-card" key={card.label}>
                            <div className={`admin-stat-icon ${card.type}`}>
                                {card.icon}
                            </div>
                            <h3>{card.value ?? 0}</h3>
                            <p>{card.label}</p>
                        </div>
                    ))}
                </div>
            </section><section className="admin-management-section">

            <div className="admin-section-title">
                <h2>Platform Management</h2>
                <p>Manage registered users and job postings.</p>
            </div>

            <div className="admin-tabs">
                <button
                    className={activeTab === 'users' ? 'active' : ''}
                    onClick={() => setActiveTab('users')}
                >
                    👥 User Management
                </button>

                <button
                    className={activeTab === 'jobs' ? 'active' : ''}
                    onClick={() => setActiveTab('jobs')}
                >
                    💼 Job Management
                </button>
            </div>

            {activeTab === 'users' && (
                <div className="admin-panel">

                    <div className="admin-panel-header">
                        <div>
                            <h3>Registered Users</h3>
                            <p>View and manage HireHub accounts.</p>
                        </div>

                        <span className="admin-count">
                                {users.length} users on this page
                            </span>
                    </div>

                    <div className="admin-toolbar">
                        <input
                            type="text"
                            placeholder="Search name or email..."
                            value={userSearch}
                            onChange={e => setUserSearch(e.target.value)}
                        />

                        <select
                            value={roleFilter}
                            onChange={e => setRoleFilter(e.target.value)}
                        >
                            <option value="ALL">All Roles</option>
                            <option value="CANDIDATE">Candidates</option>
                            <option value="RECRUITER">Recruiters</option>
                            <option value="ADMIN">Admins</option>
                        </select>
                    </div>

                    {usersLoading ? (
                        <div className="admin-empty">Loading users...</div>
                    ) : filteredUsers.length === 0 ? (
                        <div className="admin-empty">
                            No matching users found.
                        </div>
                    ) : (
                        <div className="admin-table-wrapper">
                            <table className="admin-table">
                                <thead>
                                <tr>
                                    <th>User</th>
                                    <th>Email</th>
                                    <th>Role</th>
                                    <th>Registered</th>
                                    <th>Status</th>
                                    <th>Action</th>
                                </tr>
                                </thead>

                                <tbody>
                                {filteredUsers.map(user => (
                                    <tr key={user.id}>
                                        <td>
                                            <strong>{user.fullName}</strong>
                                            <small>ID: {user.id}</small>
                                        </td>

                                        <td>{user.email}</td>

                                        <td>
                                                    <span className={roleClass(user.role)}>
                                                        {user.role}
                                                    </span>
                                        </td>

                                        <td>{formatDate(user.createdAt)}</td>

                                        <td>
                                                    <span className={`user-status ${user.enabled ? 'enabled' : 'disabled'}`}>
                                                        {user.enabled ? 'Active' : 'Inactive'}
                                                    </span>
                                        </td>

                                        <td>
                                            {user.role === 'ADMIN' ? (
                                                <span className="protected-label">
                                                            Protected
                                                        </span>
                                            ) : (
                                                <button
                                                    className={`status-action ${user.enabled ? 'deactivate' : 'activate'}`}
                                                    disabled={updatingUserId === user.id}
                                                    onClick={() => handleUserStatus(user)}
                                                >
                                                    {updatingUserId === user.id
                                                        ? 'Updating...'
                                                        : user.enabled
                                                            ? 'Deactivate'
                                                            : 'Activate'}
                                                </button>
                                            )}
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </div>
                    )}

                    <div className="admin-pagination">
                        <button
                            disabled={userPage === 0 || usersLoading}
                            onClick={() => setUserPage(p => p - 1)}
                        >
                            Previous
                        </button>

                        <span>
                                Page {userPage + 1} of {Math.max(userTotalPages, 1)}
                            </span>

                        <button
                            disabled={userPage + 1 >= userTotalPages || usersLoading}
                            onClick={() => setUserPage(p => p + 1)}
                        >
                            Next
                        </button>
                    </div>
                </div>
            )}

            {activeTab === 'jobs' && (
                <div className="admin-panel">

                    <div className="admin-panel-header">
                        <div>
                            <h3>Job Listings</h3>
                            <p>Monitor and manage all platform job postings.</p>
                        </div>

                        <span className="admin-count">
                                {jobs.length} jobs on this page
                            </span>
                    </div>

                    <div className="admin-toolbar">
                        <input
                            type="text"
                            placeholder="Search title, company or recruiter..."
                            value={jobSearch}
                            onChange={e => setJobSearch(e.target.value)}
                        />
                    </div>

                    {jobsLoading ? (
                        <div className="admin-empty">Loading jobs...</div>
                    ) : filteredJobs.length === 0 ? (
                        <div className="admin-empty">
                            No matching jobs found.
                        </div>
                    ) : (
                        <div className="admin-table-wrapper">
                            <table className="admin-table">
                                <thead>
                                <tr>
                                    <th>Job</th>
                                    <th>Recruiter</th>
                                    <th>Posted</th>
                                    <th>Status</th>
                                    <th>Removal</th>
                                    <th>Action</th>
                                </tr>
                                </thead>

                                <tbody>
                                {filteredJobs.map(job => (
                                    <tr key={job.id}>
                                        <td>
                                            <strong>{job.title}</strong>
                                            <small>{job.companyName}</small>
                                        </td>

                                        <td>
                                            {job.recruiterName || '—'}
                                            <small>{job.recruiterEmail || ''}</small>
                                        </td>

                                        <td>{formatDate(job.createdAt)}</td>

                                        <td>
                                                    <span className={`job-status ${(job.status || 'unknown').toLowerCase()}`}>
                                                        {job.status || 'Not specified'}
                                                    </span>
                                        </td>

                                        <td>
                                            {job.removed ? (
                                                <span className="user-status disabled">
                                                            Removed
                                                        </span>
                                            ) : (
                                                <span className="user-status enabled">
                                                            Available
                                                        </span>
                                            )}
                                        </td>

                                        <td>
                                            <button
                                                className="status-action deactivate"
                                                disabled={job.removed || deletingJobId === job.id}
                                                onClick={() => handleDeleteJob(job)}
                                            >
                                                {deletingJobId === job.id
                                                    ? 'Removing...'
                                                    : job.removed
                                                        ? 'Removed'
                                                        : 'Remove Job'}
                                            </button>
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </div>
                    )}

                    <div className="admin-pagination">
                        <button
                            disabled={jobPage === 0 || jobsLoading}
                            onClick={() => setJobPage(p => p - 1)}
                        >
                            Previous
                        </button>

                        <span>
                                Page {jobPage + 1} of {Math.max(jobTotalPages, 1)}
                            </span>

                        <button
                            disabled={jobPage + 1 >= jobTotalPages || jobsLoading}
                            onClick={() => setJobPage(p => p + 1)}
                        >
                            Next
                        </button>
                    </div>
                </div>
            )}

        </section>

            <div className="admin-footer">
                HireHub Administration Portal
            </div>

        </main>
    );
}

export default AdminDashboard;