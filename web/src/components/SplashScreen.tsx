import React, { useEffect, useState } from 'react';
import { Sparkles } from 'lucide-react';

interface SplashScreenProps {
  onComplete: () => void;
  statusMessage?: string;
}

export const SplashScreen: React.FC<SplashScreenProps> = ({ onComplete, statusMessage }) => {
  const [fading, setFading] = useState(false);
  const [currentMessage, setCurrentMessage] = useState('Connecting to SK-MarketHub...');

  const messages = [
    '🇮🇳 Welcome to SK-MarketHub',
    'India\'s Favorite Shopping Marketplace...',
    'Connecting securely with Verified OTP...',
    'SHOP SMART. LIVE BETTER.'
  ];

  useEffect(() => {
    let msgIdx = 0;
    const interval = setInterval(() => {
      msgIdx = (msgIdx + 1) % messages.length;
      setCurrentMessage(messages[msgIdx]);
    }, 1200);

    const timer = setTimeout(() => {
      setFading(true);
      setTimeout(() => {
        onComplete();
      }, 500);
    }, 3500);

    return () => {
      clearInterval(interval);
      clearTimeout(timer);
    };
  }, []);

  return (
    <div
      style={{
        position: 'fixed',
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        backgroundColor: '#000080',
        zIndex: 9999,
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        color: '#FFFFFF',
        opacity: fading ? 0 : 1,
        transition: 'opacity 0.5s ease-out',
        pointerEvents: fading ? 'none' : 'auto'
      }}
    >
      {/* Background Soft Saffron/Green Aura */}
      <div
        style={{
          position: 'absolute',
          width: '400px',
          height: '400px',
          borderRadius: '50%',
          background: 'radial-gradient(circle, rgba(255, 153, 51, 0.2) 0%, rgba(0, 0, 128, 0) 70%)',
          pointerEvents: 'none'
        }}
      />

      {/* HD Waving Indian Flag Image Frame */}
      <div
        style={{
          position: 'relative',
          borderRadius: '16px',
          padding: '8px',
          backgroundColor: '#ffffff',
          boxShadow: '0 0 35px rgba(255, 153, 51, 0.4)',
          marginBottom: '20px',
          animation: 'pulse 2s infinite',
          maxWidth: '300px',
          overflow: 'hidden'
        }}
      >
        <img
          src="/indian_flag.png"
          alt="Indian Waving Flag"
          style={{ width: '280px', height: '160px', objectFit: 'cover', borderRadius: '12px' }}
        />
      </div>

      {/* Brand Title */}
      <h1
        style={{
          fontSize: '32px',
          fontWeight: 800,
          margin: '0 0 6px 0',
          color: '#FF9933',
          letterSpacing: '1px',
          fontFamily: 'system-ui, sans-serif'
        }}
      >
        SK-MarketHub
      </h1>

      {/* Brand Tagline */}
      <div
        style={{
          fontSize: '13px',
          fontWeight: 800,
          color: '#FFFFFF',
          letterSpacing: '2px',
          marginBottom: '32px',
          display: 'flex',
          alignItems: 'center',
          gap: '6px'
        }}
      >
        <Sparkles size={14} color="#FF9933" />
        <span>🇮🇳 INDIA'S FAVORITE MARKETPLACE</span>
        <Sparkles size={14} color="#138808" />
      </div>

      {/* Tricolor Circular Progress Ring */}
      <div style={{ position: 'relative', width: '48px', height: '48px', marginBottom: '16px' }}>
        <div
          style={{
            width: '100%',
            height: '100%',
            borderRadius: '50%',
            border: '4px solid #138808',
            borderTopColor: '#FF9933',
            borderRightColor: '#FFFFFF',
            animation: 'spin 1s linear infinite'
          }}
        />
      </div>

      {/* Loading Status Text */}
      <div style={{ fontSize: '13px', color: '#FFE0B2', fontWeight: 700, letterSpacing: '0.5px' }}>
        {statusMessage || currentMessage}
      </div>

      <style>{`
        @keyframes spin {
          0% { transform: rotate(0deg); }
          100% { transform: rotate(360deg); }
        }
      `}</style>
    </div>
  );
};
