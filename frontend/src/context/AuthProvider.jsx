
import {
    useState,
    useEffect,
    useCallback,
    useRef
} from "react";

import AuthContext from "./AuthContext.js";

import {
    getCurrentUser,
    logout as logoutApi
} from "../api/authApi.js";

import {
    isAuthenticationLost
} from "../utils/authErrors.js";


const INITIAL_STATE = {

    status: "loading",

    user: null,

    error: null
};


export default function AuthProvider({ children }) {

    const [auth, setAuth] =
        useState(INITIAL_STATE);

    const [loggingOut, setLoggingOut] =
        useState(false);

    const activeRequest = useRef(null);

    const logoutInProgress = useRef(false);


    // ====================================================
    // 1. Clear local authentication state
    // ====================================================

    const invalidateSession = useCallback(
        (error = null) => {

            activeRequest.current?.abort();

            activeRequest.current = null;

            setAuth({

                status: "unauthenticated",

                user: null,

                error
            });
        },
        []
    );


    // ====================================================
    // 2. Retrieve current employee
    // ====================================================
    
    const loadUser = useCallback(() => {
    
        if (logoutInProgress.current) {
            return;
        }
    
        // Cancel any previous authentication request.
    
        activeRequest.current?.abort();
    
        const controller = new AbortController();
    
        activeRequest.current = controller;
    
        return getCurrentUser(controller.signal)
    
            .then(user => {
            
                if (
                    controller.signal.aborted ||
                    activeRequest.current !== controller
                ) {
                    return;
                }
            
                setAuth({
                
                    status: "authenticated",
                
                    user,
                
                    error: null
                });
            })
        
            .catch(error => {
            
                if (
                    controller.signal.aborted ||
                    activeRequest.current !== controller ||
                    error.name === "AbortError"
                ) {
                    return;
                }
            
                if (isAuthenticationLost(error)) {
                
                    setAuth({
                    
                        status: "unauthenticated",
                    
                        user: null,
                    
                        error
                    });
                
                } else {
                
                    setAuth({
                    
                        status: "error",
                    
                        user: null,
                    
                        error
                    });
                }
            })
        
            .finally(() => {
            
                if (activeRequest.current === controller) {
                
                    activeRequest.current = null;
                }
            });
        
    }, []);
    
    
    // Explicit authentication refresh
    
    const refreshUser = useCallback(() => {
    
        if (logoutInProgress.current) {
            return;
        }
    
        setAuth(INITIAL_STATE);
    
        return loadUser();
    
    }, [loadUser]);
    
    
    // ====================================================
    // 3. Initial authentication check
    // ====================================================
    
    useEffect(() => {
    
        loadUser();
    
        return () => {
        
            activeRequest.current?.abort();
        
            activeRequest.current = null;
        };
    
    }, [loadUser]);
    

    // ====================================================
    // 4. Handle authentication failures from API requests
    // ====================================================

    const handleAuthError = useCallback(
        (error) => {

            if (isAuthenticationLost(error)) {

                invalidateSession(error);

                return true;
            }

            return false;
        },

        [invalidateSession]
    );


    // ====================================================
    // 5. Logout
    // ====================================================

    const signOut = useCallback(async () => {

        if (logoutInProgress.current) {
            return;
        }

        logoutInProgress.current = true;

        setLoggingOut(true);

        activeRequest.current?.abort();

        activeRequest.current = null;

        try {

            await logoutApi();

            invalidateSession();

        } catch (error) {

            // Authentication may already have expired
            // or been revoked before logout.

            if (isAuthenticationLost(error)) {

                invalidateSession(error);

            } else {

                // Preserve the authenticated UI if
                // logout could not be confirmed.

                throw error;
            }

        } finally {

            logoutInProgress.current = false;

            setLoggingOut(false);
        }

    }, [invalidateSession]);


    // ====================================================
    // 6. Expose authentication information
    // ====================================================

    const value = {

        status: auth.status,

        user: auth.user,

        error: auth.error,

        isAuthenticated:
            auth.status === "authenticated",

        isAdmin:
            auth.user?.role === "ADMIN",

        loggingOut,

        refreshUser,

        signOut,

        handleAuthError
    };


    return (

        <AuthContext.Provider value={value}>

            {children}

        </AuthContext.Provider>
    );
}
