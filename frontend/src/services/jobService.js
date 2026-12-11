import api from './api';

// Get all jobs
export const getAllJobs = async () => {
    const response = await api.get('/jobs');
    return response.data;
};

// Get job by ID
export const getJobById = async (id) => {
    const response = await api.get(`/jobs/${id}`);
    return response.data;
};

// Create a new job (Recruiter)
export const createJob = async (jobData) => {
    const response = await api.post('/jobs', jobData);
    return response.data;
};

// Update an existing job (Recruiter)
export const updateJob = async (id, jobData) => {
    const response = await api.put(`/jobs/${id}`, jobData);
    return response.data;
};

// Delete a job
export const deleteJob = async (id) => {
    const response = await api.delete(`/jobs/${id}`);
    return response.data;
};