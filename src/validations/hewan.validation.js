const { body } = require('express-validator');

/**
 * Payload untuk membuat data hewan baru.
 * Status bersifat opsional dan akan memakai nilai default "tersedia".
 */
exports.createHewan = [
  body('nama').trim().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').trim().notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga')
    .isNumeric().withMessage('Harga harus berupa angka')
    .custom((value) => Number(value) > 0).withMessage('Harga harus lebih dari 0'),
  body('tanggal_lahir')
    .isDate().withMessage('Format tanggal salah (YYYY-MM-DD)')
    .custom((value) => new Date(value) <= new Date()).withMessage('Tanggal lahir tidak boleh di masa depan'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual']).withMessage('Status harus tersedia atau terjual'),
];

/**
 * Payload untuk memperbarui data hewan.
 * Semua field opsional, tetapi bila dikirim harus tetap valid.
 */
exports.updateHewan = [
  body('nama').optional().trim().notEmpty().withMessage('Nama hewan tidak boleh kosong'),
  body('jenis').optional().trim().notEmpty().withMessage('Jenis hewan tidak boleh kosong'),
  body('harga')
    .optional()
    .isNumeric().withMessage('Harga harus berupa angka')
    .custom((value) => Number(value) > 0).withMessage('Harga harus lebih dari 0'),
  body('tanggal_lahir')
    .optional()
    .isDate().withMessage('Format tanggal salah (YYYY-MM-DD)')
    .custom((value) => new Date(value) <= new Date()).withMessage('Tanggal lahir tidak boleh di masa depan'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual']).withMessage('Status harus tersedia atau terjual'),
];
