package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.Contact;
import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.repository.ContactRepository;
import com.pacopix.pacopix_app.repository.PixKeyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactService {

    private final ContactRepository contactRepository;
    private final PixKeyRepository pixKeyRepository;

    public ContactService(ContactRepository contactRepository, PixKeyRepository pixKeyRepository) {
        this.contactRepository = contactRepository;
        this.pixKeyRepository = pixKeyRepository;
    }

    public List<Contact> listarContatosPorConta(Long accountId) {
        return contactRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
    }

    public Contact salvarContatoPorChave(Account account, String pixKeyValue) {
        if (pixKeyValue == null || pixKeyValue.trim().isEmpty()) {
            throw new RuntimeException("A chave PIX é obrigatória.");
        }

        String keyClean = pixKeyValue.trim();

        PixKey pixKey = pixKeyRepository.findByKey(keyClean)
                .orElseThrow(() -> new RuntimeException("A chave PIX informada não existe no sistema."));

        if (pixKey.getAccount().getId().equals(account.getId())) {
            throw new RuntimeException("Não é permitido adicionar uma chave PIX da sua própria conta aos contatos.");
        }

        if (contactRepository.existsByAccountIdAndPixKeyValue(account.getId(), keyClean)) {
            throw new RuntimeException("Esta chave PIX já está cadastrada na sua lista de contatos.");
        }

        String contactName = (pixKey.getAccount().getUser() != null)
                ? pixKey.getAccount().getUser().getName()
                : "Titular da Conta";

        String keyType = (pixKey.getType() != null)
                ? pixKey.getType().name()
                : "RANDOM";

        Contact contact = new Contact();
        contact.setAccount(account);
        contact.setName(contactName);
        contact.setPixKeyValue(keyClean);
        contact.setPixKeyType(keyType);

        return contactRepository.save(contact);
    }

    public void deletarContato(Long contactId, Long accountId) {
        Contact contact = contactRepository.findByIdAndAccountId(contactId, accountId)
                .orElseThrow(() -> new RuntimeException("Contato não encontrado ou não pertence a esta conta."));

        contactRepository.delete(contact);
    }
}