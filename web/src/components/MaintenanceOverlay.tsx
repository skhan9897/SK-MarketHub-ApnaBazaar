import React, { useEffect, useState } from 'react';
import { appService } from '../services/api';
import { IndianFlagLoader } from './IndianFlagLoader';
import { RefreshCw, Wrench } from 'lucide-react';

export const MaintenanceOverlay: React.FC = () => {
  const [deploymentInfo, setDeploymentInfo] = useState<any>(null);

  useEffect(() => {
    checkStatus();
    const interval = setInterval(checkStatus, 15000); // Check every 15s
    return () => clearInterval(interval);
  }, []);

  const checkStatus = async () => {
    try {
      const data = await appService.getDeploymentStatus();
      if (data) setDeploymentInfo(data);
    } catch (e) {
      console.error('Failed to fetch deployment status');
    }
  };

  if (!deploymentInfo || deploymentInfo.deploymentStatus !== 'DEPLOYING') {
    return null;
  }

  return (
    <div
      style={{
        position: 'fixed',
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        backgroundColor: '#000080',
        zIndex: 999999,
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        color: '#ffffff',
        padding: '24px',
        textAlign: 'center'
      }}
    >
      <IndianFlagLoader size="large" message="SK-MarketHub is being updated..." />

      <div style={{ maxWidth: '500px', marginTop: '20px', backgroundColor: '#1751A8', padding: '24px', borderRadius: '12px', border: '2px solid #FF9933', boxShadow: '0 8px 24px rgba(0,0,0,0.3)' }}>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '8px', color: '#FF9933', fontSize: '18px', fontWeight: 800, marginBottom: '12px' }}>
          <Wrench size={22} />
          <span>Server Deployment in Progress</span>
        </div>
        <p style={{ fontSize: '14px', color: '#FFE0B2', lineHeight: 1.6, margin: '0 0 20px 0' }}>
          {deploymentInfo.maintenanceMessage || 'Some services may be temporarily unavailable while we deploy the latest improvements.'}
        </p>

        <button
          onClick={checkStatus}
          style={{
            backgroundColor: '#FF9933',
            color: '#000080',
            border: 'none',
            padding: '10px 20px',
            borderRadius: '6px',
            fontWeight: 800,
            fontSize: '14px',
            cursor: 'pointer',
            display: 'inline-flex',
            alignItems: 'center',
            gap: '8px'
          }}
        >
          <RefreshCw size={16} />
          <span>Check Status</span>
        </button>
      </div>
    </div>
  );
};
