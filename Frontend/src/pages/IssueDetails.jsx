import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import api from "../services/api";

const IssueDetails = () => {
    const navigate = useNavigate();
    const user = JSON.parse(localStorage.getItem("user"));
    const { issueId } = useParams();

    const [issue, setIssue] = useState(null);
    const [comments, setComments] = useState([]);
    const [commentText, setCommentText] = useState("");
    const [history, setHistory] = useState([]);

    const [status, setStatus] = useState("");
    const [priority, setPriority] = useState("");

    const [users, setUsers] = useState([]);
    const [assigneeId, setAssigneeId] = useState("");

    const [error, setError] = useState("");

    useEffect(() => {
        const fetchIssue = async () => {
            try {
                const issueResponse = await api.get(`/issues/${issueId}`);
                setIssue(issueResponse.data);
                setStatus(issueResponse.data.status);
                setPriority(issueResponse.data.priority);
                setAssigneeId(issueResponse.data.assigneeId || "");

                const commentsResponse = await api.get(
                    `/issues/${issueId}/comments`
                );
                setComments(commentsResponse.data);

                const historyResponse = await api.get(
                    `/issues/${issueId}/history`
                );

                setHistory(historyResponse.data);

                const usersResponse = await api.get("/users");
                setUsers(usersResponse.data);
            } catch (error) {
                console.error("Failed to fetch issue:", error);
            }
        };

        fetchIssue();
    }, [issueId]);

    if (!issue) {
        return <p className="p-8">Loading...</p>;
    }

    const handleAddComment = async () => {
        setError("");
        if (!commentText.trim()) {
            return;
        }

        try {
            const response = await api.post(
                `/issues/${issueId}/comments`,
                {
                    content: commentText,
                }
            );
            setComments((prevComments) => [

                ...prevComments,
                response.data,
            ]);

            setCommentText("");
        } catch (error) {
            console.error("Failed to add comment:", error);

            if (error.response?.status === 403) {
                setError("You are not allowed to add a comment.");
            } else if (error.response?.status === 404) {
                setError("Issue not found.");
            } else {
                setError("Failed to add comment. Please try again.");
            }
        }
    };

    const handleUpdateIssue = async () => {
        setError("");
        try {
            const response = await api.put(`/issues/${issueId}`, {
                title: issue.title,
                description: issue.description,
                status: status,
                priority: priority,
                projectId: issue.projectId,
                assigneeId: assigneeId || null,
            });

            setIssue(response.data);

            alert("Issue updated successfully");
        } catch (error) {
            console.error("Failed to update issue:", error);

            if (error.response?.status === 403) {
                setError("You are not allowed to update this issue.");
            } else if (error.response?.status === 404) {
                setError("Issue not found.");
            } else if (error.response?.status === 400) {
                setError("Invalid issue data.");
            } else {
                setError("Failed to update issue. Please try again.");
            }
        }
    };

    const handleDeleteIssue = async () => {
        if (!window.confirm("Are you sure you want to delete this issue?")) {
            return;
        }

        try {
            await api.delete(`/issues/${issueId}`);

            navigate(`/dashboard/projects/${issue.projectId}`);
        } catch (error) {
            console.error("Failed to delete issue:", error);

            if (error.response?.status === 403) {
                setError("You are not allowed to delete this issue.");
            } else if (error.response?.status === 409) {
                setError(
                    "This issue cannot be deleted because it has comments or activity history."
                );
            } else {
                setError("Failed to delete issue. Please try again.");
            }
        }
    };

    return (
        <div className="min-h-screen bg-gray-100 p-8">
            <button
                onClick={() => navigate(-1)}
                className="mb-6 text-blue-600 hover:text-blue-800 font-medium"
            >
                ← Back to Project
            </button>
            <div className="max-w-4xl mx-auto bg-white p-8 rounded-xl shadow">
                <input
                    type="text"
                    value={issue.title}
                    onChange={(e) =>
                        setIssue({
                            ...issue,
                            title: e.target.value,
                        })
                    }
                    className="w-full text-3xl font-bold text-gray-900 border-b border-gray-300 focus:outline-none focus:border-blue-500"
                />

                <textarea
                    value={issue.description || ""}
                    onChange={(e) =>
                        setIssue({
                            ...issue,
                            description: e.target.value,
                        })
                    }
                    rows="5"
                    className="w-full mt-4 border border-gray-300 rounded-lg p-4 text-gray-600 focus:outline-none focus:ring-2 focus:ring-blue-500"
                />

                <div className="grid grid-cols-2 gap-6 mt-8">
                    {/* Status */}
                    <div>
                        <p className="text-sm text-gray-400">Status</p>

                        <select
                            value={status}
                            onChange={(e) => setStatus(e.target.value)}
                            className="mt-1 border border-gray-300 rounded-lg px-3 py-2"
                        >

                            <option value="TODO">TODO</option>
                            <option value="IN_PROGRESS">IN_PROGRESS</option>
                            <option value="IN_REVIEW">IN_REVIEW</option>
                            <option value="TESTING">TESTING</option>
                            <option value="DONE">DONE</option>
                        </select>
                    </div>
                    {/* Priority */}
                    <div>
                        <p className="text-sm text-gray-400">Priority</p>
                        <select
                            value={priority}
                            onChange={(e) => setPriority(e.target.value)}
                            className="mt-1 border border-gray-300 rounded-lg px-3 py-2"
                        >
                            <option value="LOW">LOW</option>
                            <option value="MEDIUM">MEDIUM</option>
                            <option value="HIGH">HIGH</option>
                            <option value="CRITICAL">CRITICAL</option>
                        </select>

                    </div>

                    <div>
                        <p className="text-sm text-gray-400">Reporter</p>
                        <p className="font-medium mt-1">
                            {issue.reporterName}
                        </p>
                    </div>

                    <div>
                        <p className="text-sm text-gray-400">Assignee</p>

                        <select
                            value={assigneeId}
                            onChange={(e) => setAssigneeId(e.target.value)}
                            className="mt-1 border border-gray-300 rounded-lg px-3 py-2"
                        >
                            <option value="">Unassigned</option>

                            {users.map((user) => (
                                <option key={user.id} value={user.id}>
                                    {user.name}
                                </option>
                            ))}
                        </select>
                    </div>
                    {error && (
                        <p className="mt-4 text-red-600 font-medium">
                            {error}
                        </p>
                    )}
                    {(user?.role !== "DEVELOPER" ||
                        user?.userId === issue.assigneeId) && (
                            <button
                                onClick={handleUpdateIssue}
                                className="mt-6 bg-blue-600 text-white px-5 py-2 rounded-lg hover:bg-blue-700 transition"
                            >
                                Update Issue
                            </button>
                        )}
                    {user?.role !== "DEVELOPER" && (
                        <button
                            onClick={handleDeleteIssue}
                            className="ml-3 mt-6 bg-red-600 text-white px-5 py-2 rounded-lg hover:bg-red-700 transition"
                        >
                            Delete Issue
                        </button>
                    )}
                </div>
            </div>

            <div className="max-w-4xl mx-auto mt-8">
                <h2 className="text-2xl font-bold text-gray-900 mb-5">
                    Comments
                </h2>

                {/* Comments list */}
                <div className="space-y-4">
                    {comments.map((comment) => (
                        <div
                            key={comment.id}
                            className="bg-white p-5 rounded-xl shadow"
                        >
                            <p className="font-semibold text-gray-900">
                                {comment.authorName}
                            </p>

                            <p className="text-gray-600 mt-2">
                                {comment.content}
                            </p>

                            <p className="text-sm text-gray-400 mt-3">
                                {comment.createdAt}
                            </p>
                        </div>
                    ))}
                </div>

                <div className="mt-6">
                    <textarea
                        value={commentText}
                        onChange={(e) => setCommentText(e.target.value)}
                        placeholder="Write a comment..."
                        className="w-full border border-gray-300 rounded-lg p-4 focus:outline-none focus:ring-2 focus:ring-blue-500"
                        rows="4"
                    />

                    <button
                        onClick={handleAddComment}
                        className="mt-3 bg-blue-600 text-white px-5 py-2 rounded-lg hover:bg-blue-700 transition"
                    >
                        Add Comment
                    </button>
                </div>
            </div>

            <div className="max-w-4xl mx-auto mt-8">
                <h2 className="text-2xl font-bold text-gray-900 mb-5">
                    Activity
                </h2>

                <div className="space-y-4">
                    {history.map((item) => (
                        <div
                            key={item.id}
                            className="bg-white p-5 rounded-xl shadow"
                        >
                            <p className="font-semibold text-gray-900">
                                {item.userName}
                            </p>

                            <p className="text-gray-600 mt-2">
                                {item.action}
                            </p>

                            {item.oldValue && (
                                <p className="text-sm text-gray-500 mt-1">
                                    From: {item.oldValue}
                                </p>
                            )}

                            {item.newValue && (
                                <p className="text-sm text-gray-500 mt-1">
                                    To: {item.newValue}
                                </p>
                            )}

                            <p className="text-sm text-gray-400 mt-3">
                                {item.createdAt}
                            </p>
                        </div>
                    ))}
                </div>
            </div>
        </div>
    );
}

export default IssueDetails
