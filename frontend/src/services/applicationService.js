import api from './api';

// Candidate applies for a job
export const applyForJob = async (jobId) => {
    const response = await api.post(`/applications/jobs/${jobId}`);
    return response.data;
};

// Candidate views their applications
export const getMyApplications = async () => {
    const response = await api.get('/applications/my');
    return response.data;
};

// Recruiter views applications for their jobs
export const getRecruiterApplications = async () => {
    const response = await api.get('/applications/recruiter');
    return response.data;
};

// Recruiter accepts or rejects an application
export const updateApplicationStatus = async (
    applicationId,
    status
) => {
    const response = await api.put(
        `/applications/${applicationId}/status`,
        null,
        {
            params: { status },
        }
    );

    return response.data;
};