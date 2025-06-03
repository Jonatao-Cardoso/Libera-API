package com.libera.app.utils;

import java.util.Arrays;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.libera.app.document.category.DocumentCategory;
import com.libera.app.document.category.DocumentCategoryRepository;
import com.libera.app.document.type.DocumentType;
import com.libera.app.document.type.DocumentTypeRepository;
import com.libera.app.user.User;
import com.libera.app.user.UserRepository;
import com.libera.app.user.roles.UserRole;
import com.libera.app.user.roles.UserRoleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DatabaseInitializer {
        private final UserRoleRepository roleRepository;
        private final UserRepository userRepository;
        private final DocumentCategoryRepository documentCategoryRepository;
        private final DocumentTypeRepository documentTypeRepository;

        public void createRolesAndUser(PasswordEncoder passwordEncoder) {
                if (roleRepository.findAll().isEmpty()) {
                        roleRepository.saveAll(Arrays.asList(UserRole.builder().name("ROOT").build(),
                                        UserRole.builder().name("ADMIN").build(),
                                        UserRole.builder().name("USER").build()));
                }

                if (userRepository.findAll().isEmpty()) {
                        userRepository.save(User.builder().fullname("Administrador Geral").phone("911111111")
                                        .email("admin@gmail.com").password(passwordEncoder.encode("firewall"))
                                        .roles(Arrays.asList(roleRepository.findByName("ROOT").get())).build());
                }
        }

        public void createCategoriesAndDocumentTypes() {
                if (documentCategoryRepository.findAll().isEmpty()) {
                        documentCategoryRepository.saveAll(Arrays.asList(
                                        DocumentCategory.builder().name("Impostos").build(),
                                        DocumentCategory.builder().name("Contribuição Social").build(),
                                        DocumentCategory.builder().name("Fecho de Contas").build(),
                                        DocumentCategory.builder().name("Cobrança de Documentos").build()));
                }

                if (documentTypeRepository.findAll().isEmpty()) {
                        documentTypeRepository.saveAll(Arrays.asList(
                                        DocumentType.builder().name("Imposto de Selo")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Impostos").get())
                                                        .build(),
                                        DocumentType.builder().name("Imposto Industrial - Mapa Retenção na Fonte")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Impostos").get())
                                                        .build(),
                                        DocumentType.builder().name("Imposto Predial")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Impostos").get())
                                                        .build(),
                                        DocumentType.builder().name("IRT")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Impostos").get())
                                                        .build(),
                                        DocumentType.builder().name("Mapa de Apuramento")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Impostos").get())
                                                        .build(),
                                        DocumentType.builder().name("Retenção de Imposto Industrial")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Impostos").get())
                                                        .build(),
                                        DocumentType.builder().name("Mapa de Guia de Pagamento INSS")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Contribuição Social").get())
                                                        .build(),
                                        DocumentType.builder().name("Mapa de Salário")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Contribuição Social").get())
                                                        .build(),
                                        DocumentType.builder().name("Mapa de Segurança Social")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Contribuição Social").get())
                                                        .build(),
                                        DocumentType.builder().name("Cobrança de Documentos")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Cobrança de Documentos").get())
                                                        .build(),
                                        DocumentType.builder().name("Nota de Liquidação")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Cobrança de Documentos").get())
                                                        .build(),

                                        DocumentType.builder().name("Balancete")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Fecho de Contas").get())
                                                        .build(),
                                        DocumentType.builder().name("Demonstração de Resultado")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Fecho de Contas").get())
                                                        .build(),
                                        DocumentType.builder().name("Demonstração de Fluxo de Caixa")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Fecho de Contas").get())
                                                        .build(),
                                        DocumentType.builder().name("Balanço")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Fecho de Contas").get())
                                                        .build(),
                                        DocumentType.builder().name("Ficheiro Saft")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Cobrança de Documentos").get())
                                                        .build(),
                                        DocumentType.builder().name("Extratos Bancarios")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Cobrança de Documentos").get())
                                                        .build(),
                                        DocumentType.builder().name("Folha de Caixa")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Cobrança de Documentos").get())
                                                        .build(),
                                        DocumentType.builder().name("Factura Genérica")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Cobrança de Documentos").get())
                                                        .build(),
                                        DocumentType.builder().name("Outros Documentos")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Cobrança de Documentos").get())
                                                        .build(),
                                        DocumentType.builder().name("Mapa/Resumo de Vendas")
                                                        .documentCategory(documentCategoryRepository
                                                                        .findByName("Cobrança de Documentos").get())
                                                        .build()));
                }
        }
}
