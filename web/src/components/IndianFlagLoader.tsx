import React from 'react';

interface IndianFlagLoaderProps {
  message?: string;
  size?: 'small' | 'medium' | 'large' | 'fullscreen';
}

export const IndianFlagLoader: React.FC<IndianFlagLoaderProps> = ({
  message = 'Bringing your shopping experience to life...',
  size = 'medium'
}) => {
  if (size === 'small') {
    return (
      <div style={{ display: 'inline-flex', alignItems: 'center', gap: '8px' }}>
        <div
          style={{
            width: '18px',
            height: '18px',
            borderRadius: '50%',
            border: '3px solid #138808',
            borderTopColor: '#FF9933',
            borderRightColor: '#FFFFFF',
            animation: 'spin 0.8s linear infinite'
          }}
        />
        <style>{`@keyframes spin { 0% { transform: rotate(0deg); } 100% { transform: rotate(360deg); } }`}</style>
      </div>
    );
  }

  const containerStyle: React.CSSProperties = size === 'fullscreen'
    ? {
        position: 'fixed',
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        backgroundColor: 'rgba(0, 0, 128, 0.95)',
        zIndex: 99999,
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        color: '#FFFFFF'
      }
    : {
        padding: '32px 16px',
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        color: '#212121'
      };

  return (
    <div style={containerStyle}>
      {/* Indian Waving Flag Image Box */}
      <div
        style={{
          position: 'relative',
          borderRadius: '12px',
          padding: '6px',
          backgroundColor: '#ffffff',
          boxShadow: '0 4px 20px rgba(255, 153, 51, 0.3)',
          marginBottom: '16px',
          animation: 'flagPulse 2s infinite ease-in-out',
          maxWidth: '220px',
          overflow: 'hidden'
        }}
      >
        <img
          src="/indian_flag.png"
          alt="Indian Waving Flag"
          style={{ width: '200px', height: '110px', objectFit: 'cover', borderRadius: '8px' }}
        />
      </div>

      <h3 style={{ fontSize: '18px', fontWeight: 800, margin: '0 0 4px 0', color: size === 'fullscreen' ? '#FF9933' : '#2874F0' }}>
        SK-MarketHub
      </h3>

      <p style={{ fontSize: '13px', fontWeight: 700, margin: '0 0 16px 0', color: size === 'fullscreen' ? '#FFE0B2' : '#138808' }}>
        {message}
      </p>

      {/* Tricolor Ring */}
      <div
        style={{
          width: '36px',
          height: '36px',
          borderRadius: '50%',
          border: '3px solid #138808',
          borderTopColor: '#FF9933',
          borderRightColor: '#FFFFFF',
          animation: 'spin 0.8s linear infinite'
        }}
      />

      <style>{`
        @keyframes spin { 0% { transform: rotate(0deg); } 100% { transform: rotate(360deg); } }
        @keyframes flagPulse { 0%, 100% { transform: scale(1); } 50% { transform: scale(1.03); } }
      `}</style>
    </div>
  );
};
