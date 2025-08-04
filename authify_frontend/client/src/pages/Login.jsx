
import React, { useContext, useState } from 'react';
import axios from 'axios';
import { assets } from '../assets/assets';
import { useNavigate } from 'react-router-dom';
import { AppContext } from '../context/AppContext'; // Adjust path if needed
import { toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css'; // If not already in your App.js

 
const Login = () => {
  const [isCreateAccount, setIsCreateAccount] = useState(false);
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const {backendURL,setIsLoggedIn,getUserData} = useContext(AppContext);
  const navigate = useNavigate();

  const handleSubmit = async (e) => { 
    e.preventDefault();
    axios.defaults.withCredentials =true;
    setLoading(true);

    try {
      if (isCreateAccount) {
        // Handle sign-up logic
        console.log('Signing up with:', { name, email, password });
       const response = await axios.post(`${backendURL}/register`,{name,email,password})
       if(response.status === 201){
        navigate('/');
        toast.success("Account created successfully!");
       }else{
        toast.error("Email already exists!");
       } 
      } else {
        // Handle login logic
        console.log('Logging in with:', { email, password });
       const response =  await axios.post(`${backendURL}/login`,{email,password});
       if(response.status === 200){
        setIsLoggedIn(true); 
        getUserData();
        navigate('/'); 
       }else{
        toast.error("Email or Password Is Incorrect!"); 
       }
      }
    } catch (error) {
        toast.error(error.response.data.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="position-relative vh-100 bg-light">
      {/* Logo top-left */}
      <div className="position-absolute top-0 start-0 p-4 d-flex align-items-center gap-2">
        <img src={assets.authify} alt="logo" width={32} height={32} />
        <span className="fw-bold fs-4 text-dark">Authify</span>
      </div>

      {/* Centered form card */}
      <div className="d-flex justify-content-center align-items-center h-100">
        <div className="card p-4 shadow-sm" style={{ width: '100%', maxWidth: '400px' }}>
          <h3 className="text-center mb-3">
            {isCreateAccount ? 'Create Account' : 'Login'}
          </h3>
          <form onSubmit={handleSubmit}>
            {isCreateAccount && (
              <div className="mb-3">
                <label htmlFor="name" className="form-label">Full Name</label>
                <input
                  type="text"
                  className="form-control"
                  id="name"
                  placeholder="Enter full name"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  required
                />
              </div>
            )}
            <div className="mb-3">
              <label htmlFor="email" className="form-label">Email address</label>
              <input
                type="email"
                className="form-control"
                id="email"
                placeholder="Enter email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>
            <div className="mb-3">
              <label htmlFor="password" className="form-label">Password</label>
              <input
                type="password"
                className="form-control"
                id="password"
                placeholder="Enter password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />
            </div>
            <button type="submit" className="btn btn-primary w-100" disabled={loading}>
              {loading ? 'Please wait...' : isCreateAccount ? 'Sign Up' : 'Login'}
              <i className="bi bi-arrow-right ms-2"></i>
            </button>
          </form>

          {!isCreateAccount && (
            <div className="text-center mt-3">
              <a href="/reset-password" className="text-decoration-none">Forgot Password?</a>
            </div>
          )}

          <div className="text-center mt-3">
            <small>
              {isCreateAccount ? 'Already have an account?' : "Don't have an account?"}{' '}
              <button
                type="button"
                onClick={() => setIsCreateAccount(!isCreateAccount)}
                className="btn btn-link p-0 text-primary"
              >
                {isCreateAccount ? 'Login' : 'Sign up'}
              </button>
            </small>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Login;
