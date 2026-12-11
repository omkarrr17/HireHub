import api from './api';

// Get admin dashboard statistics
export const getAdminStatistics = async () => {
    const response = await api.get('/admin/statistics');
    return response.data;
};

// Get all users with pagination
export const getAdminUsers = async (
    page = 0,
    size = 20,
    sortBy = 'createdAt',
    direction = 'desc'
) => {
    const response = await api.get('/admin/users', {
        params: { page, size, sortBy, direction }
    });

    return response.data;
};

// Update user active/inactive status
export const updateUserStatus = async (userId, enabled) => {
    const response = await api.patch(
        `/admin/users/${userId}/status`,
        { enabled }
    );

    return response.data;
};

// Get all jobs with pagination
export const getAdminJobs = async (
    page = 0,
    size = 20,
    sortBy = 'createdAt',
    direction = 'desc'
) => {
    const response = await api.get('/admin/jobs', {
        params: { page, size, sortBy, direction }
    });

    return response.data;
};

// Delete a job through admin API
export const deleteAdminJob = async (jobId) => {
    const response = await api.delete(`/admin/jobs/${jobId}`);
    return response.data;
};