package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.service.PixKeyService;
import com.pacopix.pacopix_app.service.PixService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/pix-keys")
public class PixKeyController {

    private final PixKeyService pixKeyService;
    private final PixService pixService;

    @PostMapping("/associate")
    public String associarChave(
            @RequestParam String chave,
            @RequestParam Long contaId,
            RedirectAttributes redirectAttributes) {

        try {
            pixKeyService.associarChave(chave, contaId);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Chave PIX adicionada com sucesso!"
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/pix/keys?accountId=" + contaId;
    }

    @PostMapping("/delete")
    public String excluirChave(
            @RequestParam Long id,
            @RequestParam Long accountId,
            RedirectAttributes redirectAttributes) {

        try {
            pixKeyService.excluirChave(id, accountId);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Chave PIX excluída com sucesso!"
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/pix/keys?accountId=" + accountId;
    }

    @PostMapping("/update")
    public String alterarChave(
            @RequestParam Long id,
            @RequestParam Long accountId,
            @RequestParam String chave,
            RedirectAttributes redirectAttributes) {

        try {
            pixKeyService.alterarChave(id, accountId, chave);
            redirectAttributes.addFlashAttribute("success", "Chave PIX alterada com sucesso!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/pix/keys?accountId=" + accountId;
    }

    @PostMapping("/random/{accountId}")
    public String gerarChaveAleatoria(
            @PathVariable Long accountId,
            RedirectAttributes redirectAttributes) {

        try {
            pixService.generateRandomKey(accountId);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Chave PIX aleatória gerada com sucesso!"
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/pix/keys?accountId=" + accountId;
    }
}
