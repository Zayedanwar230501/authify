
import React, { createContext, useState } from 'react'; 
import axios from 'axios';
import { toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
// Create the context
export const AppContext = createContext();

export const AppContextProvider = ({ children }) => {
    const backendURL = 'http://localhost:8080/api/v1.0';  // or import from constants

    const [isLoggedIn, setIsLoggedIn] = useState(false);
    const [userData, setUserData] = useState(null);

    const getUserData = async()=>{
        try{
            const response = await axios.get(`${backendURL}`+"/profile")
            if(response.status === 200){
                setUserData(response.data);
            }else{
                toast.error("Unable to retrieve profile");
            }
        }catch(error){
            toast.error(error.message);
        }
    }

    const contextValue = {
        backendURL,
        isLoggedIn, setIsLoggedIn,
        userData, setUserData,
        getUserData,
    };

    return (
        <AppContext.Provider value={contextValue}>
            {children}
        </AppContext.Provider>
    );
};
