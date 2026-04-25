import React from 'react';

// Common props for icons: { size, className }
const IconWrapper = ({ size = 24, className = '', children, ...props }) => (
  <svg
    xmlns="http://www.w3.org/2000/svg"
    viewBox="0 0 24 24"
    width={size}
    height={size}
    fill="currentColor"
    className={`inline-block ${className}`}
    {...props}
  >
    {children}
  </svg>
);

// 1. Saraswati: Book (Education)
export const BookIcon = (props) => (
  <IconWrapper {...props}>
    <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20" stroke="currentColor" strokeWidth="1.5" fill="none" />
    <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z" stroke="currentColor" strokeWidth="1.5" fill="none" />
    <path d="M8 7h8 M8 11h8" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" fill="none" />
  </IconWrapper>
);

// 2. Ganesha: Elephant Face
export const ElephantIcon = (props) => (
  <IconWrapper {...props}>
    <path d="M8 8a4 4 0 1 1 8 0c0 1.5-1 3-3 4v6a2 2 0 1 1-2-2v-3a2 2 0 0 0-2 2v2a1 1 0 0 1-2 0v-2" stroke="currentColor" strokeWidth="1.5" fill="none"/>
    <path d="M4 10a4 4 0 0 1 4-4 M20 10a4 4 0 0 0-4-4" stroke="currentColor" strokeWidth="1.5" fill="none" />
    <circle cx="10" cy="8" r="1" fill="currentColor"/>
    <circle cx="14" cy="8" r="1" fill="currentColor"/>
  </IconWrapper>
);

// 3. Shiva: Shivling with snake
export const ShivlingIcon = (props) => (
  <IconWrapper {...props}>
    <path d="M6 18h12v2H6z" fill="currentColor"/>
    <path d="M8 18V8a4 4 0 0 1 8 0v10zM12 4v2" stroke="currentColor" strokeWidth="1.5" fill="none"/>
    <path d="M9 11h6 M9 13h6 M11 15h2" stroke="currentColor" strokeWidth="1" fill="none"/>
    <path d="M16 12s3-1 3-3-1-3-3-3" stroke="currentColor" strokeWidth="1.5" fill="none"/>
  </IconWrapper>
);

// 4. Krishna: Flute with a hint of feather
export const FluteIcon = (props) => (
  <IconWrapper {...props}>
    <path d="M3 21l18-18" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
    <circle cx="15" cy="9" r="0.5" fill="currentColor"/>
    <circle cx="13" cy="11" r="0.5" fill="currentColor"/>
    <circle cx="11" cy="13" r="0.5" fill="currentColor"/>
    <circle cx="9" cy="15" r="0.5" fill="currentColor"/>
    <path d="M16 3c1-1 3-1 5 1s1 5-1 6-4-1-5-3" stroke="currentColor" strokeWidth="1.5" fill="none"/>
  </IconWrapper>
);

// 5. Durga: Lion
export const LionIcon = (props) => (
  <IconWrapper {...props}>
    <path d="M12 18a4 4 0 0 0 4-4 4 4 0 0 0-8 0 4 4 0 0 0 4 4z" stroke="currentColor" strokeWidth="1.5" fill="none"/>
    <path d="M9 12h.01M15 12h.01M12 15s-.5 1-1 1M12 15s.5 1 1 1 M10 6.5s-2-2-4-1 1 3 1 3" stroke="currentColor" strokeWidth="1.5" fill="none"/>
    <path d="M14 6.5s2-2 4-1-1 3-1 3 M12 3a9 9 0 0 0-7.3 14" stroke="currentColor" strokeWidth="1.5" strokeDasharray="3 3" fill="none"/>
  </IconWrapper>
);

// 6. Vishnu: Chakra
export const ChakraIcon = (props) => (
  <IconWrapper {...props}>
    <circle cx="12" cy="12" r="9" stroke="currentColor" strokeWidth="1.5" fill="none"/>
    <circle cx="12" cy="12" r="3" stroke="currentColor" strokeWidth="1.5" fill="none"/>
    <path d="M12 3v6M12 15v6M3 12h6M15 12h6M5.6 5.6l4.2 4.2M14.2 14.2l4.2 4.2M5.6 18.4l4.2-4.2M14.2 9.8l4.2-4.2" stroke="currentColor" strokeWidth="1.5" fill="none"/>
  </IconWrapper>
);

// 7. Hanuman: Gadha (Mace)
export const GadhaIcon = (props) => (
  <IconWrapper {...props}>
    <circle cx="12" cy="7" r="4" stroke="currentColor" strokeWidth="1.5" fill="none"/>
    <path d="M14 8h2 M8 8h2 M12 3v2 M12 11v10 M10 21h4" stroke="currentColor" strokeWidth="1.5" fill="none"/>
  </IconWrapper>
);

// 8. Rama: Bow and Arrow
export const BowIcon = (props) => (
  <IconWrapper {...props}>
    <path d="M4 12c0-4.4 3.6-8 8-8s8 3.6 8 8" stroke="currentColor" strokeWidth="1.5" fill="none" />
    <path d="M12 4v16" stroke="currentColor" strokeWidth="1.5" fill="none" />
    <path d="M9 17l3 3 3-3" stroke="currentColor" strokeWidth="1.5" fill="none" />
  </IconWrapper>
);

// 9. Lakshmi: Lotus hint
export const LotusIcon = (props) => (
  <IconWrapper {...props}>
    <path d="M12 21c-2-3-5-4-5-7s2-5 5-5 5 2 5 5-3 4-5 7z" stroke="currentColor" strokeWidth="1.5" fill="none" />
    <path d="M7 14c-2 0-3-1-3-3s2-3 4-2 M17 14c2 0 3-1 3-3s-2-3-4-2" stroke="currentColor" strokeWidth="1.5" fill="none" />
  </IconWrapper>
);

// 10. Shani: Lamp / Iron element
export const LampIcon = (props) => (
  <IconWrapper {...props}>
    <path d="M12 7v10 M8 17h8 M10 7a2 2 0 0 1 4 0" stroke="currentColor" strokeWidth="1.5" fill="none" />
    <circle cx="12" cy="5" r="1" fill="currentColor" />
  </IconWrapper>
);

// A generic temple icon for fallback/Home
export const TempleIcon = (props) => (
  <IconWrapper {...props}>
    <path d="M12 2L4 10h16z M8 10v12 M16 10v12 M4 22h16 M12 14v8" stroke="currentColor" strokeWidth="1.5" fill="none"/>
  </IconWrapper>
);

export const getDeityIcon = (deityId, props) => {
  switch (deityId) {
    case 'deity_saraswati': return <BookIcon {...props} />;
    case 'deity_ganesha': return <ElephantIcon {...props} />;
    case 'deity_shiva': return <ShivlingIcon {...props} />;
    case 'deity_krishna': return <FluteIcon {...props} />;
    case 'deity_durga': return <LionIcon {...props} />;
    case 'deity_vishnu': return <ChakraIcon {...props} />;
    case 'deity_hanuman': return <GadhaIcon {...props} />;
    case 'deity_rama': return <BowIcon {...props} />;
    case 'deity_lakshmi': return <LotusIcon {...props} />;
    case 'deity_shani': return <LampIcon {...props} />;
    default: return <TempleIcon {...props} />;
  }
};
