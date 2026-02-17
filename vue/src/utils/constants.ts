
import { SeatStatus } from '@/types';

// Generate a grid of seats for a zone
const generateSeats = (zoneId, rows, cols) => {
  const seats = [];
  for (let r = 0; r < rows; r++) {
    for (let c = 0; c < cols; c++) {
      const rand = Math.random();
      let status = SeatStatus.AVAILABLE;
      if (rand > 0.7) status = SeatStatus.OCCUPIED;
      else if (rand > 0.9) status = SeatStatus.VIOLATION;
      else if (rand > 0.65) status = SeatStatus.RESERVED;

      if (c === 2 || c === 5 || r === 4) continue;

      seats.push({
        id: `${zoneId}-${r}-${c}`,
        label: `${String.fromCharCode(65 + r)}${c + 1}`,
        status,
        hasPower: Math.random() > 0.5,
        type: Math.random() > 0.8 ? 'sofa' : 'regular',
        x: c,
        y: r,
      });
    }
  }
  return seats;
};

export const MOCK_ZONES = [
  { id: '1A', name: '社会科学阅览室 (1F)', floor: 1, seats: generateSeats('1A', 8, 8) },
  { id: '2A', name: '文学艺术阅览室 (2F)', floor: 2, seats: generateSeats('2A', 10, 12) },
  { id: '2B', name: '静修自习区 (2F)', floor: 2, seats: generateSeats('2B', 6, 8) },
  { id: '3A', name: '自然科学阅览室 (3F)', floor: 3, seats: generateSeats('3A', 8, 10) },
];

export const MOCK_SEMINAR_ROOMS = [
  { 
    id: 's1', 
    name: '海森堡研讨间 (301)', 
    capacity: 6, 
    status: SeatStatus.AVAILABLE, 
    image: 'https://images.unsplash.com/photo-1497366216548-37526070297c?auto=format&fit=crop&q=80&w=600',
    facilities: ['4K显示屏', '白板', '隔音墙'],
    nextAvailable: '立即'
  },
  { 
    id: 's2', 
    name: '图灵研讨间 (302)', 
    capacity: 8, 
    status: SeatStatus.OCCUPIED, 
    image: 'https://images.unsplash.com/photo-1517502884422-41e157d25888?auto=format&fit=crop&q=80&w=600',
    facilities: ['投影仪', '会议音响', '白板'],
    nextAvailable: '14:00'
  },
  { 
    id: 's3', 
    name: '居里研讨间 (303)', 
    capacity: 4, 
    status: SeatStatus.AVAILABLE, 
    image: 'https://images.unsplash.com/photo-1577412647305-991150c7d163?auto=format&fit=crop&q=80&w=600',
    facilities: ['白板', '电源插座'],
    nextAvailable: '立即'
  },
  { 
    id: 's4', 
    name: '香农研讨间 (304)', 
    capacity: 12, 
    status: SeatStatus.RESERVED, 
    image: 'https://images.unsplash.com/photo-1542744173-8e7e53415bb0?auto=format&fit=crop&q=80&w=600',
    facilities: ['双投影', '视频会议系统', '独立空调'],
    nextAvailable: '16:30'
  },
];

export const APP_NAME = "高校图书馆预约";

export const STUDENT_USER = {
  id: 's123',
  name: '李明',
  avatar: 'https://picsum.photos/200',
  role: 'student',
  creditScore: 95,
  studentId: '2021001052',
  department: '计算机科学与技术学院',
  major: '软件工程',
  email: 'liming@univ.edu.cn'
};

export const ADMIN_USER = {
  id: 'a001',
  name: '王老师 (管理员)',
  avatar: 'https://ui-avatars.com/api/?name=Admin&background=0D8ABC&color=fff',
  role: 'admin',
  creditScore: 100
};

export const MOCK_STUDENT_LIST = [
  STUDENT_USER,
  {
    id: 's124',
    name: '张伟',
    avatar: 'https://ui-avatars.com/api/?name=Zhang+Wei&background=random',
    role: 'student',
    creditScore: 55,
    studentId: '2021001053',
    department: '外国语学院',
    major: '英语',
    email: 'zhangwei@univ.edu.cn'
  },
  {
    id: 's125',
    name: '王芳',
    avatar: 'https://ui-avatars.com/api/?name=Wang+Fang&background=random',
    role: 'student',
    creditScore: 100,
    studentId: '2021001054',
    department: '经济管理学院',
    major: '会计学',
    email: 'wangfang@univ.edu.cn'
  },
  {
    id: 's126',
    name: '刘洋',
    avatar: 'https://ui-avatars.com/api/?name=Liu+Yang&background=random',
    role: 'student',
    creditScore: 78,
    studentId: '2021001055',
    department: '土木工程学院',
    major: '建筑学',
    email: 'liuyang@univ.edu.cn'
  },
  {
    id: 's127',
    name: '陈静',
    avatar: 'https://ui-avatars.com/api/?name=Chen+Jing&background=random',
    role: 'student',
    creditScore: 92,
    studentId: '2021001056',
    department: '艺术学院',
    major: '视觉传达',
    email: 'chenjing@univ.edu.cn'
  }
];

export const CHART_DATA = [
  { time: '08:00', value: 20 },
  { time: '09:00', value: 45 },
  { time: '10:00', value: 78 },
  { time: '11:00', value: 92 },
  { time: '12:00', value: 85 },
  { time: '13:00', value: 60 },
  { time: '14:00', value: 88 },
  { time: '15:00', value: 95 },
  { time: '16:00', value: 90 },
  { time: '17:00', value: 70 },
  { time: '18:00', value: 50 },
  { time: '19:00', value: 65 },
  { time: '20:00', value: 40 },
  { time: '21:00', value: 20 },
];

export const MOCK_ANNOUNCEMENTS = [
  { id: '1', title: '关于期末考试期间开馆时间延长的通知', content: '为满足同学们的复习需求，本周起图书馆闭馆时间延长至 23:30。', date: '2023-11-20', type: 'notice' },
  { id: '2', title: '严禁占座行为的整治公告', content: '请离馆时务必带走个人物品，超过30分钟未归将视为违规占座。', date: '2023-11-18', type: 'alert' },
  { id: '3', title: '新进一批文学类畅销书', content: '欢迎各位同学前往2楼文学阅览室借阅。', date: '2023-11-15', type: 'news' },
];

export const MOCK_RESERVATIONS = [
  { id: 'r1', seatLabel: 'B05', zoneName: '文学艺术阅览室 (2F)', startTime: '09:00', endTime: '12:00', status: 'active', isCheckedIn: false, type: 'seat', date: '2023-11-22' },
  { id: 'r2', seatLabel: 'A12', zoneName: '社会科学阅览室 (1F)', startTime: '14:00', endTime: '16:00', status: 'completed', isCheckedIn: true, type: 'seat', date: '2023-11-21' },
  { id: 'r3', seatLabel: 'C03', zoneName: '静修自习区 (2F)', startTime: '18:00', endTime: '20:00', status: 'cancelled', isCheckedIn: false, type: 'seat', date: '2023-11-20' },
];

export const MOCK_CREDIT_LOGS = [
  { id: 'l1', action: '完美履约', change: 1, date: '2023-11-20' },
  { id: 'l2', action: '违规占座 (未签到)', change: -5, date: '2023-11-15' },
  { id: 'l3', action: '监督举报有效', change: 2, date: '2023-11-10' },
];
